package cn.ronghuanet.hr.department.service;

import cn.ronghuanet.basic.BusinessException;
import cn.ronghuanet.basic.base.BaseServiceImpl;
import cn.ronghuanet.basic.context.UserContext;
import cn.ronghuanet.basic.util.SnowflakeIdGenerator;
import cn.ronghuanet.hr.department.domain.HrDepartment;
import cn.ronghuanet.hr.department.mapper.HrDepartmentMapper;
import cn.ronghuanet.hr.department.query.HrDepartmentQuery;
import cn.ronghuanet.hr.employee.mapper.HrEmployeeMapper;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class HrDepartmentService
        extends BaseServiceImpl<HrDepartment, HrDepartmentQuery, HrDepartment, HrDepartmentMapper> {

    private final HrEmployeeMapper employeeMapper;

    public HrDepartmentService(HrDepartmentMapper mapper, SnowflakeIdGenerator idGenerator,
                               HrEmployeeMapper employeeMapper) {
        super(mapper, idGenerator, HrDepartmentQuery::new);
        this.employeeMapper = employeeMapper;
    }

    @Override
    protected String entityName() {
        return "部门";
    }

    public List<HrDepartment> tree() {
        Long tenantId = UserContext.currentTenantId();
        if (tenantId == null) {
            return List.of();
        }
        List<HrDepartment> all = mapper.selectAll(tenantId);
        Map<Long, HrDepartment> map = new LinkedHashMap<>();
        all.forEach(d -> {
            d.setChildren(new ArrayList<>());
            map.put(d.getId(), d);
        });
        List<HrDepartment> roots = new ArrayList<>();
        for (HrDepartment d : all) {
            HrDepartment parent = map.get(d.getParentId());
            if (parent != null) {
                parent.getChildren().add(d);
            } else {
                roots.add(d);
            }
        }
        return roots;
    }

    @Override
    protected void beforeDeleteById(Long id) {
        if (mapper.countChildren(id) > 0) {
            throw new BusinessException("存在子部门，不能删除");
        }
        if (employeeMapper.countByDept(id) > 0) {
            throw new BusinessException("部门下存在员工，不能删除");
        }
    }
}
