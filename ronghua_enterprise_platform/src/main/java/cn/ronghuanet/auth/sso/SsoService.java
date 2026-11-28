package cn.ronghuanet.auth.sso;

import cn.ronghuanet.auth.dto.LoginRequest;
import cn.ronghuanet.auth.dto.TokenResponse;
import cn.ronghuanet.auth.sso.model.SsoCode;
import cn.ronghuanet.auth.sso.model.SsoRefresh;
import cn.ronghuanet.auth.sso.model.SsoSession;
import cn.ronghuanet.basic.BusinessException;
import cn.ronghuanet.basic.util.PasswordUtil;
import cn.ronghuanet.basic.util.SecureTokenUtil;
import cn.ronghuanet.org.domain.OrgTenant;
import cn.ronghuanet.org.domain.OrgUser;
import cn.ronghuanet.org.mapper.OrgTenantMapper;
import cn.ronghuanet.org.mapper.OrgUserMapper;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.util.UriComponentsBuilder;

import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 仿 OAuth 自研单点登录。
 *
 * <p>SID 管在不在线（Redis + 认证域 Cookie）、code 管站点交接、JWT 管调 API、
 * refresh 管续期；会话按 realm 隔离。</p>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SsoService {

    private static final int SID_BYTES = 24;
    private static final int REFRESH_BYTES = 32;
    private static final int CODE_BYTES = 24;

    private final SsoProperties properties;
    private final SsoStore store;
    private final JwtTokenUtil jwtTokenUtil;
    private final OrgUserMapper orgUserMapper;
    private final OrgTenantMapper orgTenantMapper;

    /**
     * 账号密码登录：验密、建 SID、写 Cookie、写 refresh，并返回 Token。
     */
    public TokenResponse login(LoginRequest request, HttpServletResponse response) {
        SsoClient client = requireClient(request.getClientId(), request.getRealm());
        OrgUser user = authenticate(client.getRealm(), request.getUsername(), request.getPassword());

        String sid = SecureTokenUtil.urlSafe(SID_BYTES);
        String refreshToken = SecureTokenUtil.urlSafe(REFRESH_BYTES);
        long now = System.currentTimeMillis();

        SsoSession session = new SsoSession(
                sid, user.getId(), user.getTenantId(), user.getUsername(),
                client.getClientId(), client.getRealm(), new java.util.HashMap<>(), now);
        session.getRefreshTokens().put(client.getClientId(), refreshToken);
        store.saveSession(session);
        store.saveRefresh(client.getRealm(), refreshToken,
                new SsoRefresh(sid, user.getId(), user.getTenantId(),
                        client.getClientId(), client.getRealm()));
        writeSidCookie(response, client.getRealm(), sid);
        return tokenResponse(session, client, refreshToken);
    }

    /**
     * /api/auth/sso：有 SID 则发 code 并 302 到回调；无 SID 则 302 到登录页。
     */
    public String authorize(String clientId, String redirectUri, String state,
                            String realmParam, HttpServletRequest request) {
        SsoClient client = requireClient(clientId, realmParam);
        if (!StringUtils.hasText(redirectUri) || !client.getRedirectUris().contains(redirectUri)) {
            throw new BusinessException("回调地址未登记");
        }

        String sid = readSidCookie(request, client.getRealm());
        SsoSession session = StringUtils.hasText(sid)
                ? store.getSession(client.getRealm(), sid)
                : null;
        if (session == null) {
            return buildLoginUrl(client, redirectUri, state);
        }

        // 滑动续期：有活跃访问就把 SID 的 Redis TTL 拨回 sid-ttl
        store.touchSession(client.getRealm(), sid);
        String code = SecureTokenUtil.urlSafe(CODE_BYTES);
        store.saveCode(client.getRealm(), code,
                new SsoCode(sid, session.getUserId(), session.getTenantId(),
                        session.getUsername(), clientId, client.getRealm(), redirectUri));

        Map<String, String> params = new LinkedHashMap<>();
        params.put("code", code);
        params.put("state", state);
        return appendQuery(redirectUri, params);
    }

    /**
     * 表单登录成功后回到 sso 的地址；相对路径，跟随当前入口（9999 或 Vite 代理）。
     */
    public String buildSsoUrl(String clientId, String redirectUri, String state, String realmParam) {
        SsoClient client = requireClient(clientId, realmParam);
        String targetRedirect = StringUtils.hasText(redirectUri)
                ? redirectUri
                : firstRedirect(client);
        Map<String, String> params = new LinkedHashMap<>();
        params.put("clientId", client.getClientId());
        params.put("redirectUri", targetRedirect);
        params.put("state", state);
        params.put("realm", client.getRealm());
        return appendQuery("/api/auth/sso", params);
    }

    /**
     * 一次性 code 换 access / refresh。
     */
    public TokenResponse exchangeCode(String code, String clientId, String redirectUri) {
        SsoClient client = requireClient(clientId, null);
        SsoCode ssoCode = store.consumeCode(client.getRealm(), code);
        if (ssoCode == null) {
            throw new BusinessException("授权码无效或已过期");
        }
        if (!clientId.equals(ssoCode.getClientId())
                || !client.getRealm().equals(ssoCode.getRealm())
                || !ssoCode.getRedirectUri().equals(redirectUri)) {
            throw new BusinessException("授权码与客户端/回调地址不匹配");
        }

        SsoSession session = store.getSession(client.getRealm(), ssoCode.getSid());
        if (session == null) {
            throw new BusinessException("会话已过期，请重新登录");
        }
        store.touchSession(client.getRealm(), session.getSid());

        ensureRefreshMap(session);
        String newRefresh = SecureTokenUtil.urlSafe(REFRESH_BYTES);
        // 只替换当前 client 的 refresh，不动同域其它应用
        String oldRefresh = session.getRefreshTokens().put(clientId, newRefresh);
        if (StringUtils.hasText(oldRefresh)) {
            store.deleteRefresh(client.getRealm(), oldRefresh);
        }
        session.setLastActiveAt(System.currentTimeMillis());
        store.saveSession(session);
        store.saveRefresh(client.getRealm(), newRefresh,
                new SsoRefresh(session.getSid(), session.getUserId(), session.getTenantId(),
                        clientId, client.getRealm()));
        return tokenResponse(session, client, newRefresh);
    }

    /**
     * 刷新 access：要求 SID Cookie 仍有效且与 refresh 记录的 SID 一致。
     */
    public TokenResponse refresh(String refreshToken, String clientId, HttpServletRequest request) {
        SsoClient client = requireClient(clientId, null);
        SsoRefresh refresh = store.getRefresh(client.getRealm(), refreshToken);
        if (refresh == null || !clientId.equals(refresh.getClientId())
                || !client.getRealm().equals(refresh.getRealm())) {
            throw new BusinessException("刷新令牌无效或已过期");
        }

        String cookieSid = readSidCookie(request, client.getRealm());
        if (!StringUtils.hasText(cookieSid) || !cookieSid.equals(refresh.getSid())) {
            throw new BusinessException("会话已失效，请重新登录");
        }
        SsoSession session = store.getSession(client.getRealm(), refresh.getSid());
        if (session == null) {
            throw new BusinessException("会话已过期，请重新登录");
        }
        store.touchSession(client.getRealm(), session.getSid());

        ensureRefreshMap(session);
        String newRefresh = SecureTokenUtil.urlSafe(REFRESH_BYTES);
        store.deleteRefresh(client.getRealm(), refreshToken);
        String oldRefresh = session.getRefreshTokens().put(clientId, newRefresh);
        if (StringUtils.hasText(oldRefresh) && !oldRefresh.equals(refreshToken)) {
            store.deleteRefresh(client.getRealm(), oldRefresh);
        }
        session.setLastActiveAt(System.currentTimeMillis());
        store.saveSession(session);
        store.saveRefresh(client.getRealm(), newRefresh,
                new SsoRefresh(session.getSid(), session.getUserId(), session.getTenantId(),
                        clientId, client.getRealm()));
        return tokenResponse(session, client, newRefresh);
    }

    /**
     * 只退出当前 realm：删该域 SID、refresh，清对应 Cookie；不动其它域。
     */
    public void logout(String realmParam, HttpServletRequest request, HttpServletResponse response) {
        String realm = StringUtils.hasText(realmParam)
                ? realmParam.trim().toUpperCase()
                : "PLATFORM";
        String sid = readSidCookie(request, realm);
        if (StringUtils.hasText(sid)) {
            SsoSession session = store.getSession(realm, sid);
            if (session != null) {
                ensureRefreshMap(session);
                session.getRefreshTokens().values().forEach(token -> {
                    if (StringUtils.hasText(token)) {
                        store.deleteRefresh(realm, token);
                    }
                });
            }
            store.deleteSession(realm, sid);
        }
        clearSidCookie(response, realm);
    }

    private void ensureRefreshMap(SsoSession session) {
        if (session.getRefreshTokens() == null) {
            session.setRefreshTokens(new java.util.HashMap<>());
        }
    }

    /**
     * 登录页失败时回到登录页，避免直接输出 JSON。
     */
    public String buildLoginErrorUrl(String clientId, String realmParam) {
        SsoClient client = requireClient(clientId, realmParam);
        Map<String, String> params = new LinkedHashMap<>();
        params.put("error", "1");
        return appendQuery(client.getLoginUrl(), params);
    }

    // ---------------------------------------------------------------- 私有方法

    private SsoClient requireClient(String clientId, String realmParam) {
        SsoClient client = properties.findClient(clientId);
        if (client == null) {
            throw new BusinessException("客户端不存在或未登记");
        }
        if (!StringUtils.hasText(client.getRealm())) {
            throw new BusinessException("客户端未配置登录域");
        }
        if (StringUtils.hasText(realmParam)
                && !client.getRealm().equalsIgnoreCase(realmParam.trim())) {
            throw new BusinessException("登录域与客户端不匹配");
        }
        return client;
    }

    /**
     * 按 realm 选择账号来源：
     * PLATFORM → org_user(tenant_id=0, user_type=3)
     * B        → org_user(tenant_id>0, user_type=1, 租户启用)
     * C        → org_user(tenant_id=0, user_type=2)
     */
    private OrgUser authenticate(String realm, String username, String password) {
        if (!StringUtils.hasText(username) || !StringUtils.hasText(password)) {
            throw new BusinessException("用户名和密码不能为空");
        }
        List<OrgUser> users = orgUserMapper.selectListByUsername(username.trim());
        if (users == null || users.isEmpty()) {
            throw new BusinessException("用户名或密码错误");
        }
        for (OrgUser user : users) {
            if (!Integer.valueOf(1).equals(user.getStatus())) {
                continue;
            }
            if ("PLATFORM".equalsIgnoreCase(realm)) {
                if (!Long.valueOf(0L).equals(user.getTenantId())
                        || !Integer.valueOf(3).equals(user.getUserType())) {
                    continue;
                }
            } else if ("B".equalsIgnoreCase(realm)) {
                if (user.getTenantId() == null || user.getTenantId() <= 0
                        || !Integer.valueOf(1).equals(user.getUserType())) {
                    continue;
                }
                OrgTenant tenant = orgTenantMapper.selectById(user.getTenantId());
                if (tenant == null || !Integer.valueOf(1).equals(tenant.getStatus())) {
                    continue;
                }
            } else if ("C".equalsIgnoreCase(realm)) {
                if (!Long.valueOf(0L).equals(user.getTenantId())
                        || !Integer.valueOf(2).equals(user.getUserType())) {
                    continue;
                }
            } else {
                throw new BusinessException("不支持的登录域：" + realm);
            }
            if (PasswordUtil.matches(password, user.getPassword())) {
                return user;
            }
        }
        throw new BusinessException("用户名或密码错误，或账号不可用");
    }

    private TokenResponse tokenResponse(SsoSession session, SsoClient client, String refreshToken) {
        String accessToken = jwtTokenUtil.createAccessToken(
                session.getUserId(), session.getTenantId(), session.getUsername(),
                session.getSid(), client.getRealm(), client.getClientId(),
                properties.getAccessTokenTtl());
        return new TokenResponse(accessToken, refreshToken, "Bearer",
                properties.getAccessTokenTtl(), client.getRealm(), client.getClientId(),
                session.getUserId(), session.getTenantId(), session.getUsername());
    }

    private String buildLoginUrl(SsoClient client, String redirectUri, String state) {
        if (!StringUtils.hasText(client.getLoginUrl())) {
            throw new BusinessException("客户端未配置登录页");
        }
        Map<String, String> params = new LinkedHashMap<>();
        params.put("clientId", client.getClientId());
        params.put("redirectUri", redirectUri);
        params.put("state", state);
        return appendQuery(client.getLoginUrl(), params);
    }

    private String firstRedirect(SsoClient client) {
        if (client.getRedirectUris() == null || client.getRedirectUris().isEmpty()) {
            throw new BusinessException("客户端未配置回调地址");
        }
        return client.getRedirectUris().get(0);
    }

    private String appendQuery(String base, Map<String, String> params) {
        UriComponentsBuilder builder = UriComponentsBuilder.fromUriString(base);
        params.forEach((key, value) -> {
            if (StringUtils.hasText(value)) {
                builder.queryParam(key, value);
            }
        });
        return builder.build().encode().toUriString();
    }

    private void writeSidCookie(HttpServletResponse response, String realm, String sid) {
        ResponseCookie.ResponseCookieBuilder builder = ResponseCookie.from(cookieName(realm), sid)
                .httpOnly(true)
                .path("/")
                .sameSite("Lax")
                .maxAge(Duration.ofSeconds(properties.getRefreshTokenTtl()));
        if (StringUtils.hasText(properties.getCookieDomain())) {
            builder.domain(properties.getCookieDomain());
        }
        response.addHeader(HttpHeaders.SET_COOKIE, builder.build().toString());
    }

    private String readSidCookie(HttpServletRequest request, String realm) {
        Cookie[] cookies = request.getCookies();
        if (cookies == null) {
            return null;
        }
        String name = cookieName(realm);
        for (Cookie cookie : cookies) {
            if (name.equals(cookie.getName())) {
                return cookie.getValue();
            }
        }
        return null;
    }

    private void clearSidCookie(HttpServletResponse response, String realm) {
        ResponseCookie.ResponseCookieBuilder builder = ResponseCookie.from(cookieName(realm), "")
                .httpOnly(true)
                .path("/")
                .sameSite("Lax")
                .maxAge(0);
        if (StringUtils.hasText(properties.getCookieDomain())) {
            builder.domain(properties.getCookieDomain());
        }
        response.addHeader(HttpHeaders.SET_COOKIE, builder.build().toString());
    }

    private String cookieName(String realm) {
        return properties.getCookiePrefix() + realm;
    }
}
