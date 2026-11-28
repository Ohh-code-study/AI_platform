package cn.ronghuanet.hr.attendance.service;

import cn.ronghuanet.hr.attendance.domain.HrAttendance;
import cn.ronghuanet.hr.attendance.mapper.HrAttendanceMapper;
import cn.ronghuanet.hr.attendance.query.HrAttendanceQuery;
import cn.ronghuanet.basic.base.BaseServiceImpl;
import cn.ronghuanet.basic.util.SnowflakeIdGenerator;
import org.springframework.stereotype.Service;

@Service
public class HrAttendanceService
        extends BaseServiceImpl<HrAttendance, HrAttendanceQuery, HrAttendance, HrAttendanceMapper> {

    public HrAttendanceService(HrAttendanceMapper mapper, SnowflakeIdGenerator idGenerator) {
        super(mapper, idGenerator, HrAttendanceQuery::new);
    }

    @Override
    protected String entityName() {
        return "考勤";
    }
}
