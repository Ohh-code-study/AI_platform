package cn.ronghuanet.hr.attendance.mapper;

import cn.ronghuanet.hr.attendance.domain.HrAttendance;
import cn.ronghuanet.hr.attendance.query.HrAttendanceQuery;
import cn.ronghuanet.basic.base.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface HrAttendanceMapper extends BaseMapper<HrAttendance, HrAttendanceQuery, HrAttendance> {
}
