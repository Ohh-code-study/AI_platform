package cn.ronghuanet.auth.security;

import cn.ronghuanet.auth.security.annotation.NoLogin;
import cn.ronghuanet.auth.security.annotation.NoPermission;
import cn.ronghuanet.auth.security.annotation.RequiresPermission;
import cn.ronghuanet.auth.sso.SsoClient;
import cn.ronghuanet.auth.sso.SsoProperties;
import cn.ronghuanet.basic.R;
import cn.ronghuanet.basic.context.LoginUser;
import cn.ronghuanet.basic.context.UserContext;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.annotation.AnnotatedElementUtils;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import java.io.IOException;
import java.lang.annotation.Annotation;
import java.lang.reflect.Method;

/**
 * 网关之后的第二道门：认 X-User-*，再校验权限码。
 *
 * <p>顺序：@NoLogin → 无用户 401 → 装 UserContext → @NoPermission → @RequiresPermission / URL 匹配 → 403。
 * 请求结束（afterCompletion）必须清 ThreadLocal。</p>
 */
@Component
@RequiredArgsConstructor
public class AuthInterceptor implements HandlerInterceptor {

    private final PermissionService permissionService;
    private final SsoProperties ssoProperties;
    private final ObjectMapper objectMapper;

    /** 是否对未注解接口按 sys_permission.api_path 做 URL 匹配；默认关闭，避免历史数据误拦。 */
    @Value("${auth.permission.enforce-url:false}")
    private boolean enforceUrl;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws Exception {
        if (!(handler instanceof HandlerMethod handlerMethod)) {
            return true;
        }
        Method method = handlerMethod.getMethod();
        Class<?> beanType = handlerMethod.getBeanType();

        if (find(method, beanType, NoLogin.class) != null) {
            return true;
        }

        String userIdHeader = request.getHeader("X-User-Id");
        if (!StringUtils.hasText(userIdHeader)) {
            return reject(response, R.UNAUTHORIZED_CODE, "未登录或登录状态已失效");
        }

        Long userId;
        Long tenantId;
        try {
            userId = Long.valueOf(userIdHeader.trim());
            String tenantHeader = request.getHeader("X-Tenant-Id");
            tenantId = StringUtils.hasText(tenantHeader) ? Long.valueOf(tenantHeader.trim()) : null;
        } catch (NumberFormatException e) {
            return reject(response, R.UNAUTHORIZED_CODE, "用户身份信息无效");
        }

        UserContext.set(new LoginUser(
                userId,
                tenantId,
                request.getHeader("X-Username"),
                request.getHeader("X-Realm"),
                request.getHeader("X-Client-Id"),
                request.getHeader("X-Sid")));

        if (find(method, beanType, NoPermission.class) != null) {
            return true;
        }

        RequiresPermission requiresPermission = find(method, beanType, RequiresPermission.class);
        Long appId = resolveAppId(request.getHeader("X-Client-Id"));
        if (requiresPermission != null) {
            if (!permissionService.hasPermission(userId, appId, requiresPermission.value())) {
                return reject(response, R.FORBIDDEN_CODE,
                        "没有访问权限：" + requiresPermission.value());
            }
            return true;
        }

        if (enforceUrl
                && !permissionService.matchApiPermission(
                        userId, appId, request.getMethod(), request.getRequestURI())) {
            return reject(response, R.FORBIDDEN_CODE, "没有访问该接口的权限");
        }
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response,
                                Object handler, Exception ex) {
        UserContext.clear();
    }

    private Long resolveAppId(String clientId) {
        SsoClient client = ssoProperties.findClient(clientId);
        return client == null ? null : client.getAppId();
    }

    private <A extends Annotation> A find(Method method, Class<?> beanType, Class<A> type) {
        A annotation = AnnotatedElementUtils.findMergedAnnotation(method, type);
        return annotation != null ? annotation : AnnotatedElementUtils.findMergedAnnotation(beanType, type);
    }

    private boolean reject(HttpServletResponse response, int code, String message) throws IOException {
        UserContext.clear();
        response.setStatus(code);
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write(objectMapper.writeValueAsString(R.fail(code, message)));
        return false;
    }
}
