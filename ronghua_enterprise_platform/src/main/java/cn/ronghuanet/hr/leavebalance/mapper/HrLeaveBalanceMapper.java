package cn.ronghuanet.hr.leavebalance.mapper;

import cn.ronghuanet.hr.leavebalance.domain.HrLeaveBalance;
import cn.ronghuanet.hr.leavebalance.query.HrLeaveBalanceQuery;
import cn.ronghuanet.basic.base.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface HrLeaveBalanceMapper extends BaseMapper<HrLeaveBalance, HrLeaveBalanceQuery, HrLeaveBalance> {

    HrLeaveBalance selectByEmployee(@org.apache.ibatis.annotations.Param("tenantId") Long tenantId,
                                    @org.apache.ibatis.annotations.Param("employeeId") Long employeeId,
                                    @org.apache.ibatis.annotations.Param("leaveType") String leaveType,
                                    @org.apache.ibatis.annotations.Param("year") Integer year);
}
