package cn.ronghuanet.crm.common.security;

import cn.ronghuanet.crm.common.R;
import cn.ronghuanet.crm.common.context.LoginUser;
import cn.ronghuanet.crm.common.context.UserContext;
import cn.ronghuanet.crm.common.security.annotation.NoPermission;
import cn.ronghuanet.crm.common.security.annotation.RequiresPermission;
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
 * CRM 与平台同构的薄鉴权：只认网关注入的 X-User-*，再查 CRM 权限码。
 */
@Component
@RequiredArgsConstructor
public class AuthInterceptor implements HandlerInterceptor {

    private final PermissionService permissionService;
    private final ObjectMapper objectMapper;

    @Value("${crm.app-id:6}")
    private Long appId;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws Exception {
        if (!(handler instanceof HandlerMethod handlerMethod)) {
            return true;
        }
        Method method = handlerMethod.getMethod();
        Class<?> beanType = handlerMethod.getBeanType();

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
        if (requiresPermission != null
                && !permissionService.hasPermission(userId, appId, requiresPermission.value())) {
            return reject(response, R.FORBIDDEN_CODE, "没有访问权限：" + requiresPermission.value());
        }
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response,
                                Object handler, Exception ex) {
        UserContext.clear();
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
