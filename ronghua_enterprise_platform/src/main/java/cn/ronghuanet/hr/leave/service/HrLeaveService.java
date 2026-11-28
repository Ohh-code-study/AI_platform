package cn.ronghuanet.hr.leave.service;

import cn.ronghuanet.basic.BusinessException;
import cn.ronghuanet.basic.R;
import cn.ronghuanet.basic.base.BaseServiceImpl;
import cn.ronghuanet.basic.context.UserContext;
import cn.ronghuanet.basic.util.SnowflakeIdGenerator;
import cn.ronghuanet.hr.leave.domain.HrLeave;
import cn.ronghuanet.hr.leave.mapper.HrLeaveMapper;
import cn.ronghuanet.hr.leave.query.HrLeaveQuery;
import cn.ronghuanet.hr.leavebalance.domain.HrLeaveBalance;
import cn.ronghuanet.hr.leavebalance.mapper.HrLeaveBalanceMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Service
public class HrLeaveService
        extends BaseServiceImpl<HrLeave, HrLeaveQuery, HrLeave, HrLeaveMapper> {

    private final HrLeaveBalanceMapper balanceMapper;

    public HrLeaveService(HrLeaveMapper mapper, SnowflakeIdGenerator idGenerator,
                          HrLeaveBalanceMapper balanceMapper) {
        super(mapper, idGenerator, HrLeaveQuery::new);
        this.balanceMapper = balanceMapper;
    }

    @Override
    protected String entityName() {
        return "请假申请";
    }

    @Override
    protected void beforeInsert(HrLeave leave) {
        if (!StringUtils.hasText(leave.getStatus())) {
            leave.setStatus("PENDING");
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public void approve(Long id, String status, String remark) {
        HrLeave leave = mapper.selectById(id);
        if (leave == null) {
            throw new BusinessException(R.NOT_FOUND_CODE, "请假申请不存在");
        }
        if (!"PENDING".equals(leave.getStatus())) {
            throw new BusinessException("该申请已处理");
        }
        if (!"APPROVED".equals(status) && !"REJECTED".equals(status)) {
            throw new BusinessException("审批状态只能是 APPROVED/REJECTED");
        }
        leave.setStatus(status);
        leave.setApproverId(UserContext.currentUserId());
        leave.setApproveTime(LocalDateTime.now());
        leave.setApproveRemark(remark);
        mapper.update(leave);

        if ("APPROVED".equals(status)) {
            int year = leave.getStartTime() == null ? LocalDate.now().getYear() : leave.getStartTime().getYear();
            HrLeaveBalance balance = balanceMapper.selectByEmployee(
                    leave.getTenantId(), leave.getEmployeeId(), leave.getLeaveType(), year);
            if (balance == null) {
                throw new BusinessException("未找到对应假期余额");
            }
            BigDecimal days = leave.getDuration() == null ? BigDecimal.ZERO : leave.getDuration();
            BigDecimal used = balance.getUsedDays() == null ? BigDecimal.ZERO : balance.getUsedDays();
            BigDecimal remaining = balance.getRemainingDays() == null ? BigDecimal.ZERO : balance.getRemainingDays();
            balance.setUsedDays(used.add(days));
            balance.setRemainingDays(remaining.subtract(days));
            balanceMapper.update(balance);
        }
    }
}
