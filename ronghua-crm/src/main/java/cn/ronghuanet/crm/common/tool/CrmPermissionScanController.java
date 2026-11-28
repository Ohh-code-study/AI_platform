package cn.ronghuanet.crm.common.tool;

import cn.ronghuanet.crm.auth.domain.SysPermission;
import cn.ronghuanet.crm.auth.mapper.SysPermissionMapper;
import cn.ronghuanet.crm.auth.query.SysPermissionQuery;
import cn.ronghuanet.crm.common.R;
import cn.ronghuanet.crm.common.security.annotation.NoPermission;
import cn.ronghuanet.crm.common.security.annotation.RequiresPermission;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.mvc.method.RequestMappingInfo;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

/**
 * CRM 独立权限扫描工具（appId=6）。
 * 仅本机直连 9080 使用，网关不暴露该路径。
 */
@Tag(name = "CRM-权限工具")
@RestController
@RequestMapping("/crm/api/tool")
@NoPermission
@RequiredArgsConstructor
public class CrmPermissionScanController {

    private final RequestMappingHandlerMapping handlerMapping;
    private final SysPermissionMapper permissionMapper;

    @Operation(summary = "扫描 @RequiresPermission 与数据库权限码差异")
    @GetMapping("/permission/scan")
    public R<Map<String, Object>> scan() {
        Set<String> scanned = new TreeSet<>();
        Map<String, String> endpoints = new java.util.TreeMap<>();
        for (Map.Entry<RequestMappingInfo, HandlerMethod> entry : handlerMapping.getHandlerMethods().entrySet()) {
            HandlerMethod handler = entry.getValue();
            RequiresPermission annotation = handler.getMethodAnnotation(RequiresPermission.class);
            if (annotation == null || annotation.value() == null || annotation.value().isBlank()) {
                continue;
            }
            String code = annotation.value();
            scanned.add(code);
            endpoints.put(code, entry.getKey().getPatternValues().toString());
        }
        SysPermissionQuery query = new SysPermissionQuery();
        query.setAppId(6L);
        List<SysPermission> permissions = permissionMapper.selectList(query);
        Set<String> stored = new TreeSet<>();
        for (SysPermission permission : permissions) {
            if (permission.getPermCode() != null) {
                stored.add(permission.getPermCode());
            }
        }
        List<String> missing = new ArrayList<>();
        for (String code : scanned) {
            if (!stored.contains(code)) {
                missing.add(code);
            }
        }
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("appId", 6);
        data.put("scannedCodes", scanned);
        data.put("storedCodes", stored);
        data.put("missingInDb", missing);
        data.put("endpoints", endpoints);
        return R.ok(data);
    }
}
