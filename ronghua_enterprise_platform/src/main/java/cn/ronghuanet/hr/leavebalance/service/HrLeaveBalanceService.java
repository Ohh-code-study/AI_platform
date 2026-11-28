package cn.ronghuanet.hr.leavebalance.service;

import cn.ronghuanet.hr.leavebalance.domain.HrLeaveBalance;
import cn.ronghuanet.hr.leavebalance.mapper.HrLeaveBalanceMapper;
import cn.ronghuanet.hr.leavebalance.query.HrLeaveBalanceQuery;
import cn.ronghuanet.basic.base.BaseServiceImpl;
import cn.ronghuanet.basic.util.SnowflakeIdGenerator;
import org.springframework.stereotype.Service;

@Service
public class HrLeaveBalanceService
        extends BaseServiceImpl<HrLeaveBalance, HrLeaveBalanceQuery, HrLeaveBalance, HrLeaveBalanceMapper> {

    public HrLeaveBalanceService(HrLeaveBalanceMapper mapper, SnowflakeIdGenerator idGenerator) {
        super(mapper, idGenerator, HrLeaveBalanceQuery::new);
    }

    @Override
    protected String entityName() {
        return "假期余额";
    }
}
