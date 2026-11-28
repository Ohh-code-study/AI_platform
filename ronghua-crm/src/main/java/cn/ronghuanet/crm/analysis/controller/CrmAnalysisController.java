package cn.ronghuanet.crm.analysis.controller;

import cn.ronghuanet.crm.analysis.service.CrmAnalysisService;
import cn.ronghuanet.crm.common.R;
import cn.ronghuanet.crm.common.security.annotation.RequiresPermission;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@Tag(name = "CRM-销售分析")
@RestController
@RequestMapping("/crm/api/analysis")
@RequiredArgsConstructor
public class CrmAnalysisController {

    private final CrmAnalysisService analysisService;

    @Operation(summary = "销售分析总览")
    @RequiresPermission("crm:analysis:view")
    @GetMapping("/overview")
    public R<Map<String, Object>> overview() {
        return R.ok(analysisService.overview());
    }
}
