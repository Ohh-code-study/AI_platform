package cn.ronghuanet.hr.leave.mapper;

import cn.ronghuanet.hr.leave.domain.HrLeave;
import cn.ronghuanet.hr.leave.query.HrLeaveQuery;
import cn.ronghuanet.basic.base.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface HrLeaveMapper extends BaseMapper<HrLeave, HrLeaveQuery, HrLeave> {
}
