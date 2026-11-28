package cn.ronghuanet.hr.resign.service;

import cn.ronghuanet.basic.BusinessException;
import cn.ronghuanet.basic.R;
import cn.ronghuanet.basic.base.BaseServiceImpl;
import cn.ronghuanet.basic.context.UserContext;
import cn.ronghuanet.basic.util.SnowflakeIdGenerator;
import cn.ronghuanet.hr.employee.domain.HrEmployee;
import cn.ronghuanet.hr.employee.mapper.HrEmployeeMapper;
import cn.ronghuanet.hr.resign.domain.HrResign;
import cn.ronghuanet.hr.resign.mapper.HrResignMapper;
import cn.ronghuanet.hr.resign.query.HrResignQuery;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class HrResignService
        extends BaseServiceImpl<HrResign, HrResignQuery, HrResign, HrResignMapper> {

    private final HrEmployeeMapper employeeMapper;

    public HrResignService(HrResignMapper mapper, SnowflakeIdGenerator idGenerator,
                           HrEmployeeMapper employeeMapper) {
        super(mapper, idGenerator, HrResignQuery::new);
        this.employeeMapper = employeeMapper;
    }

    @Override
    protected String entityName() {
        return "离职申请";
    }

    @Transactional(rollbackFor = Exception.class)
    public void approve(Long id, String status, String remark) {
        HrResign resign = mapper.selectById(id);
        if (resign == null) {
            throw new BusinessException(R.NOT_FOUND_CODE, "离职申请不存在");
        }
        if (!"PENDING".equals(resign.getStatus())) {
            throw new BusinessException("该申请已处理");
        }
        if (!"APPROVED".equals(status) && !"REJECTED".equals(status)) {
            throw new BusinessException("审批状态只能是 APPROVED/REJECTED");
        }
        resign.setStatus("APPROVED".equals(status) ? "EFFECTIVE" : status);
        resign.setApproverId(UserContext.currentUserId());
        resign.setApproveTime(LocalDateTime.now());
        resign.setApproveRemark(remark);
        mapper.update(resign);

        if ("APPROVED".equals(status)) {
            HrEmployee employee = employeeMapper.selectById(resign.getEmployeeId());
            if (employee != null) {
                employee.setEmployStatus("LEFT");
                employee.setLeaveDate(resign.getLastWorkDate());
                employeeMapper.update(employee);
            }
        }
    }
}
