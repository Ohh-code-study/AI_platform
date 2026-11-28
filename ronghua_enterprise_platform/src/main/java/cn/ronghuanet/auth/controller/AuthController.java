package cn.ronghuanet.auth.controller;

import cn.ronghuanet.auth.dto.LoginRequest;
import cn.ronghuanet.auth.dto.RefreshRequest;
import cn.ronghuanet.auth.dto.TokenRequest;
import cn.ronghuanet.auth.dto.TokenResponse;
import cn.ronghuanet.auth.sso.SsoService;
import cn.ronghuanet.basic.BusinessException;
import cn.ronghuanet.basic.R;
import cn.ronghuanet.auth.security.annotation.NoLogin;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;

/**
 * 自研 SSO 认证入口。
 *
 * <p>所有接口都走网关白名单；@NoLogin 仅作语义标记，实际放行由网关 white-list 完成。</p>
 */
@Tag(name = "认证-SSO")
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final SsoService ssoService;

    @NoLogin
    @Operation(summary = "账号密码登录（JSON，返回 Token 并写 SID Cookie）")
    @PostMapping("/login")
    public R<TokenResponse> login(@Valid @RequestBody LoginRequest request,
                                  HttpServletResponse response) {
        return R.ok(ssoService.login(request, response));
    }

    @NoLogin
    @Operation(summary = "表单登录（Set-Cookie 后 302 回 SSO）")
    @PostMapping("/login-page")
    public ResponseEntity<Void> loginPage(
            @RequestParam String username,
            @RequestParam String password,
            @RequestParam String clientId,
            @RequestParam(required = false) String redirectUri,
            @RequestParam(required = false) String state,
            @RequestParam(required = false) String realm,
            HttpServletResponse response) {
        LoginRequest request = new LoginRequest();
        request.setUsername(username);
        request.setPassword(password);
        request.setClientId(clientId);
        request.setRealm(realm);
        try {
            ssoService.login(request, response);
        } catch (BusinessException e) {
            return redirect(ssoService.buildLoginErrorUrl(clientId, realm));
        }
        return redirect(ssoService.buildSsoUrl(clientId, redirectUri, state, realm));
    }

    @NoLogin
    @Operation(summary = "SSO 入口：有会话发 code，无会话跳登录页")
    @GetMapping("/sso")
    public ResponseEntity<Void> sso(
            @RequestParam String clientId,
            @RequestParam String redirectUri,
            @RequestParam(required = false) String state,
            @RequestParam(required = false) String realm,
            HttpServletRequest request) {
        return redirect(ssoService.authorize(clientId, redirectUri, state, realm, request));
    }

    @NoLogin
    @Operation(summary = "一次性 code 换 accessToken / refreshToken")
    @PostMapping("/token")
    public R<TokenResponse> token(@Valid @RequestBody TokenRequest request) {
        return R.ok(ssoService.exchangeCode(
                request.getCode(), request.getClientId(), request.getRedirectUri()));
    }

    @NoLogin
    @Operation(summary = "刷新 accessToken")
    @PostMapping("/refreshToken")
    public R<TokenResponse> refresh(@Valid @RequestBody RefreshRequest request,
                                    HttpServletRequest httpRequest) {
        return R.ok(ssoService.refresh(
                request.getRefreshToken(), request.getClientId(), httpRequest));
    }

    @NoLogin
    @Operation(summary = "退出当前登录域")
    @PostMapping("/logout")
    public R<Void> logout(@RequestParam(required = false) String realm,
                          HttpServletRequest request,
                          HttpServletResponse response) {
        ssoService.logout(realm, request, response);
        return R.ok();
    }

    private ResponseEntity<Void> redirect(String target) {
        return ResponseEntity.status(HttpStatus.FOUND)
                .location(URI.create(target))
                .build();
    }
}
