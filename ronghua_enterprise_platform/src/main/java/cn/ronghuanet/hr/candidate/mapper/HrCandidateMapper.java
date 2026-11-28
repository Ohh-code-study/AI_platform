package cn.ronghuanet.hr.candidate.mapper;

import cn.ronghuanet.hr.candidate.domain.HrCandidate;
import cn.ronghuanet.hr.candidate.query.HrCandidateQuery;
import cn.ronghuanet.basic.base.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface HrCandidateMapper extends BaseMapper<HrCandidate, HrCandidateQuery, HrCandidate> {
}
