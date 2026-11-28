package cn.ronghuanet.console.controller;

import cn.ronghuanet.auth.domain.SysApp;
import cn.ronghuanet.auth.domain.SysTenantApp;
import cn.ronghuanet.auth.query.SysTenantAppQuery;
import cn.ronghuanet.auth.mapper.SysAppMapper;
import cn.ronghuanet.auth.service.SysTenantAppService;
import cn.ronghuanet.basic.PageResult;
import cn.ronghuanet.basic.R;
import cn.ronghuanet.basic.context.UserContext;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Tag(name = "企业控制台-已开通应用")
@RestController
@RequestMapping("/console/api/apps")
@RequiredArgsConstructor
public class ConsoleAppController {

    private final SysTenantAppService tenantAppService;
    private final SysAppMapper appMapper;

    @Operation(summary = "本企业已开通应用")
    @GetMapping("/list")
    public R<PageResult<Map<String, Object>>> list() {
        SysTenantAppQuery query = new SysTenantAppQuery();
        query.setTenantId(UserContext.currentTenantId());
        List<SysTenantApp> apps = tenantAppService.page(query).getList();
        List<Map<String, Object>> list = new ArrayList<>();
        Long tenantId = UserContext.currentTenantId();
        for (SysTenantApp tenantApp : apps) {
            if (!tenantId.equals(tenantApp.getTenantId())) {
                continue;
            }
            SysApp app = appMapper.selectById(tenantApp.getAppId());
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("appId", tenantApp.getAppId());
            item.put("appName", app == null ? "未知应用" : app.getAppName());
            item.put("appKey", app == null ? null : app.getAppKey());
            item.put("status", tenantApp.getStatus());
            list.add(item);
        }
        return R.ok(PageResult.of(list, list.size()));
    }
}
