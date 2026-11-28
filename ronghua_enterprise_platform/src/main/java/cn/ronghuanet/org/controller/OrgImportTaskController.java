package cn.ronghuanet.org.controller;

import cn.ronghuanet.basic.base.BaseController;
import cn.ronghuanet.org.domain.OrgImportTask;
import cn.ronghuanet.org.query.OrgImportTaskQuery;
import cn.ronghuanet.org.service.OrgImportTaskService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "组织-导入任务")
@RestController
@RequestMapping("/api/org/import-task")
@RequiredArgsConstructor
public class OrgImportTaskController
        extends BaseController<OrgImportTask, OrgImportTaskQuery, OrgImportTask, OrgImportTaskService> {

    private final OrgImportTaskService orgImportTaskService;

    @Override
    protected OrgImportTaskService getService() {
        return orgImportTaskService;
    }
}
