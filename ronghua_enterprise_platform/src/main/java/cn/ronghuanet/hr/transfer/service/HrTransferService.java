package cn.ronghuanet.hr.transfer.service;

import cn.ronghuanet.basic.BusinessException;
import cn.ronghuanet.basic.R;
import cn.ronghuanet.basic.base.BaseServiceImpl;
import cn.ronghuanet.basic.context.UserContext;
import cn.ronghuanet.basic.util.SnowflakeIdGenerator;
import cn.ronghuanet.hr.employee.domain.HrEmployee;
import cn.ronghuanet.hr.employee.mapper.HrEmployeeMapper;
import cn.ronghuanet.hr.transfer.domain.HrTransfer;
import cn.ronghuanet.hr.transfer.mapper.HrTransferMapper;
import cn.ronghuanet.hr.transfer.query.HrTransferQuery;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class HrTransferService
        extends BaseServiceImpl<HrTransfer, HrTransferQuery, HrTransfer, HrTransferMapper> {

    private final HrEmployeeMapper employeeMapper;

    public HrTransferService(HrTransferMapper mapper, SnowflakeIdGenerator idGenerator,
                             HrEmployeeMapper employeeMapper) {
        super(mapper, idGenerator, HrTransferQuery::new);
        this.employeeMapper = employeeMapper;
    }

    @Override
    protected String entityName() {
        return "异动申请";
    }

    @Transactional(rollbackFor = Exception.class)
    public void approve(Long id, String status, String remark) {
        HrTransfer transfer = mapper.selectById(id);
        if (transfer == null) {
            throw new BusinessException(R.NOT_FOUND_CODE, "异动申请不存在");
        }
        if (!"PENDING".equals(transfer.getStatus())) {
            throw new BusinessException("该申请已处理");
        }
        if (!"APPROVED".equals(status) && !"REJECTED".equals(status)) {
            throw new BusinessException("审批状态只能是 APPROVED/REJECTED");
        }
        transfer.setStatus("APPROVED".equals(status) ? "EFFECTIVE" : status);
        transfer.setApproverId(UserContext.currentUserId());
        transfer.setApproveTime(LocalDateTime.now());
        transfer.setApproveRemark(remark);
        mapper.update(transfer);

        if ("APPROVED".equals(status)) {
            HrEmployee employee = employeeMapper.selectById(transfer.getEmployeeId());
            if (employee != null) {
                if (transfer.getToDeptId() != null) {
                    employee.setDeptId(transfer.getToDeptId());
                }
                if (transfer.getToPositionId() != null) {
                    employee.setPositionId(transfer.getToPositionId());
                }
                if (transfer.getToJobLevel() != null) {
                    employee.setJobLevel(transfer.getToJobLevel());
                }
                employeeMapper.update(employee);
            }
        }
    }
}
