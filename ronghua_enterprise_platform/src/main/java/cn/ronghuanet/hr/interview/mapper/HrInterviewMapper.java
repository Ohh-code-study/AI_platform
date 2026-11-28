package cn.ronghuanet.hr.interview.mapper;

import cn.ronghuanet.hr.interview.domain.HrInterview;
import cn.ronghuanet.hr.interview.query.HrInterviewQuery;
import cn.ronghuanet.basic.base.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface HrInterviewMapper extends BaseMapper<HrInterview, HrInterviewQuery, HrInterview> {
}
