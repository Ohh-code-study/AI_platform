package cn.ronghuanet.hr.dashboard.controller;

import cn.ronghuanet.auth.security.annotation.RequiresPermission;
import cn.ronghuanet.basic.R;
import cn.ronghuanet.basic.context.UserContext;
import cn.ronghuanet.hr.candidate.mapper.HrCandidateMapper;
import cn.ronghuanet.hr.candidate.query.HrCandidateQuery;
import cn.ronghuanet.hr.department.mapper.HrDepartmentMapper;
import cn.ronghuanet.hr.department.query.HrDepartmentQuery;
import cn.ronghuanet.hr.employee.mapper.HrEmployeeMapper;
import cn.ronghuanet.hr.employee.query.HrEmployeeQuery;
import cn.ronghuanet.hr.leave.mapper.HrLeaveMapper;
import cn.ronghuanet.hr.leave.query.HrLeaveQuery;
import cn.ronghuanet.hr.requisition.mapper.HrRequisitionMapper;
import cn.ronghuanet.hr.requisition.query.HrRequisitionQuery;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

@Tag(name = "HR-工作台")
@RestController
@RequestMapping("/hr/api/dashboard")
@RequiredArgsConstructor
public class HrDashboardController {

    private final HrEmployeeMapper employeeMapper;
    private final HrDepartmentMapper departmentMapper;
    private final HrRequisitionMapper requisitionMapper;
    private final HrCandidateMapper candidateMapper;
    private final HrLeaveMapper leaveMapper;

    @Operation(summary = "HR 工作台汇总")
    @RequiresPermission("hr:dashboard:view")
    @GetMapping("/summary")
    public R<Map<String, Object>> summary() {
        Long tenantId = UserContext.currentTenantId();
        HrEmployeeQuery employeeQuery = new HrEmployeeQuery();
        employeeQuery.setTenantId(tenantId);
        HrDepartmentQuery departmentQuery = new HrDepartmentQuery();
        departmentQuery.setTenantId(tenantId);
        HrRequisitionQuery openReq = new HrRequisitionQuery();
        openReq.setTenantId(tenantId);
        openReq.setStatus("OPEN");
        HrCandidateQuery candidateQuery = new HrCandidateQuery();
        candidateQuery.setTenantId(tenantId);
        HrLeaveQuery pendingLeave = new HrLeaveQuery();
        pendingLeave.setTenantId(tenantId);
        pendingLeave.setStatus("PENDING");

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("employeeCount", employeeMapper.count(employeeQuery));
        data.put("departmentCount", departmentMapper.count(departmentQuery));
        data.put("openRequisitionCount", requisitionMapper.count(openReq));
        data.put("candidateCount", candidateMapper.count(candidateQuery));
        data.put("pendingLeaveCount", leaveMapper.count(pendingLeave));
        return R.ok(data);
    }
}
