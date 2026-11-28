package cn.ronghuanet.hr.interview.service;

import cn.ronghuanet.hr.interview.domain.HrInterview;
import cn.ronghuanet.hr.interview.mapper.HrInterviewMapper;
import cn.ronghuanet.hr.interview.query.HrInterviewQuery;
import cn.ronghuanet.basic.base.BaseServiceImpl;
import cn.ronghuanet.basic.util.SnowflakeIdGenerator;
import org.springframework.stereotype.Service;

@Service
public class HrInterviewService
        extends BaseServiceImpl<HrInterview, HrInterviewQuery, HrInterview, HrInterviewMapper> {

    public HrInterviewService(HrInterviewMapper mapper, SnowflakeIdGenerator idGenerator) {
        super(mapper, idGenerator, HrInterviewQuery::new);
    }

    @Override
    protected String entityName() {
        return "面试";
    }
}
