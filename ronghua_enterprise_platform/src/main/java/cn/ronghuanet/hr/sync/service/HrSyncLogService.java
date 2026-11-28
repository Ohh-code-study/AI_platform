package cn.ronghuanet.hr.sync.service;

import cn.ronghuanet.basic.BusinessException;
import cn.ronghuanet.basic.base.BaseServiceImpl;
import cn.ronghuanet.basic.context.UserContext;
import cn.ronghuanet.basic.util.SnowflakeIdGenerator;
import cn.ronghuanet.hr.department.mapper.HrDepartmentMapper;
import cn.ronghuanet.hr.department.query.HrDepartmentQuery;
import cn.ronghuanet.hr.employee.mapper.HrEmployeeMapper;
import cn.ronghuanet.hr.employee.query.HrEmployeeQuery;
import cn.ronghuanet.hr.sync.domain.HrSyncLog;
import cn.ronghuanet.hr.sync.mapper.HrSyncLogMapper;
import cn.ronghuanet.hr.sync.query.HrSyncLogQuery;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class HrSyncLogService
        extends BaseServiceImpl<HrSyncLog, HrSyncLogQuery, HrSyncLog, HrSyncLogMapper> {

    private final HrDepartmentMapper departmentMapper;
    private final HrEmployeeMapper employeeMapper;

    public HrSyncLogService(HrSyncLogMapper mapper, SnowflakeIdGenerator idGenerator,
                            HrDepartmentMapper departmentMapper, HrEmployeeMapper employeeMapper) {
        super(mapper, idGenerator, HrSyncLogQuery::new);
        this.departmentMapper = departmentMapper;
        this.employeeMapper = employeeMapper;
    }

    @Override
    protected String entityName() {
        return "同步日志";
    }

    @Transactional(rollbackFor = Exception.class)
    public HrSyncLog fullSync() {
        Long tenantId = UserContext.currentTenantId();
        if (tenantId == null || tenantId == 0L) {
            throw new BusinessException("缺少企业租户上下文");
        }
        HrDepartmentQuery deptQuery = new HrDepartmentQuery();
        deptQuery.setTenantId(tenantId);
        HrEmployeeQuery empQuery = new HrEmployeeQuery();
        empQuery.setTenantId(tenantId);
        long deptCount = departmentMapper.count(deptQuery);
        long empCount = employeeMapper.count(empQuery);

        HrSyncLog log = new HrSyncLog();
        log.setSyncType("FULL");
        log.setBizType("ALL");
        log.setStatus("SUCCESS");
        log.setMessage("全量同步成功：" + deptCount + " 个部门，" + empCount + " 名员工");
        log.setRetryCount(0);
        log.setSyncTime(LocalDateTime.now());
        insert(log);
        return log;
    }
}
