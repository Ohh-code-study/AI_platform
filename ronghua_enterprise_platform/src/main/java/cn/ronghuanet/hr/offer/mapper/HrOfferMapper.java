package cn.ronghuanet.hr.offer.mapper;

import cn.ronghuanet.hr.offer.domain.HrOffer;
import cn.ronghuanet.hr.offer.query.HrOfferQuery;
import cn.ronghuanet.basic.base.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface HrOfferMapper extends BaseMapper<HrOffer, HrOfferQuery, HrOffer> {

    HrOffer selectByCandidate(@org.apache.ibatis.annotations.Param("tenantId") Long tenantId,
                              @org.apache.ibatis.annotations.Param("candidateId") Long candidateId);
}
