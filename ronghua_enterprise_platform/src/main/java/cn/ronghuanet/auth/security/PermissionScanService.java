package cn.ronghuanet.auth.security;

import cn.ronghuanet.auth.domain.SysPermission;
import cn.ronghuanet.auth.mapper.SysPermissionMapper;
import cn.ronghuanet.auth.security.annotation.NoLogin;
import cn.ronghuanet.auth.security.annotation.RequiresPermission;
import cn.ronghuanet.basic.util.SnowflakeIdGenerator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.annotation.AnnotatedElementUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.mvc.method.RequestMappingInfo;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;

import java.lang.annotation.Annotation;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 扫描 Controller 注解，登记权限码与免登路径。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PermissionScanService {

    private final RequestMappingHandlerMapping requestMappingHandlerMapping;
    private final SysPermissionMapper sysPermissionMapper;
    private final SnowflakeIdGenerator idGenerator;

    /**
     * 扫描 @RequiresPermission，按 appId + permCode upsert 到 sys_permission。
     */
    public int scan(Long appId) {
        int count = 0;
        for (Map.Entry<RequestMappingInfo, HandlerMethod> entry
                : requestMappingHandlerMapping.getHandlerMethods().entrySet()) {
            HandlerMethod handlerMethod = entry.getValue();
            RequiresPermission requiresPermission = find(
                    handlerMethod.getMethod(), handlerMethod.getBeanType(), RequiresPermission.class);
            if (requiresPermission == null) {
                continue;
            }
            RequestMappingInfo info = entry.getKey();
            SysPermission permission = new SysPermission();
            permission.setId(idGenerator.nextId());
            permission.setTenantId(0L);
            permission.setAppId(appId);
            permission.setPermCode(requiresPermission.value());
            permission.setPermName(StringUtils.hasText(requiresPermission.name())
                    ? requiresPermission.name()
                    : requiresPermission.value());
            permission.setResourceType(1);
            permission.setHttpMethod(firstMethod(info));
            permission.setApiPath(info.getPatternValues().stream().findFirst().orElse(null));
            permission.setStatus(1);
            sysPermissionMapper.upsert(permission);
            count++;
        }
        log.info("权限扫描完成：appId={}，登记 {} 个权限码", appId, count);
        return count;
    }

    /**
     * 扫描 @NoLogin，返回免登路径清单，用于和网关 white-list 对齐。
     */
    public List<String> scanNoLoginPaths() {
        List<String> paths = new ArrayList<>();
        for (Map.Entry<RequestMappingInfo, HandlerMethod> entry
                : requestMappingHandlerMapping.getHandlerMethods().entrySet()) {
            HandlerMethod handlerMethod = entry.getValue();
            if (find(handlerMethod.getMethod(), handlerMethod.getBeanType(), NoLogin.class) != null) {
                paths.addAll(entry.getKey().getPatternValues());
            }
        }
        return paths.stream().distinct().sorted().toList();
    }

    public int batchUpsert(List<SysPermission> permissions) {
        if (permissions == null || permissions.isEmpty()) {
            return 0;
        }
        int count = 0;
        for (SysPermission permission : permissions) {
            if (permission == null || !StringUtils.hasText(permission.getPermCode())) {
                continue;
            }
            if (permission.getId() == null) {
                permission.setId(idGenerator.nextId());
            }
            if (permission.getTenantId() == null) {
                permission.setTenantId(0L);
            }
            if (permission.getResourceType() == null) {
                permission.setResourceType(1);
            }
            if (permission.getStatus() == null) {
                permission.setStatus(1);
            }
            sysPermissionMapper.upsert(permission);
            count++;
        }
        return count;
    }

    private String firstMethod(RequestMappingInfo info) {
        return info.getMethodsCondition().getMethods().stream()
                .findFirst()
                .map(RequestMethod::name)
                .orElse(null);
    }

    private <A extends Annotation> A find(Method method, Class<?> beanType, Class<A> type) {
        A annotation = AnnotatedElementUtils.findMergedAnnotation(method, type);
        return annotation != null ? annotation : AnnotatedElementUtils.findMergedAnnotation(beanType, type);
    }
}
