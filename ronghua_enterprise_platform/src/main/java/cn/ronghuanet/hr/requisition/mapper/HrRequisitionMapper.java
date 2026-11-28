package cn.ronghuanet.hr.requisition.mapper;

import cn.ronghuanet.hr.requisition.domain.HrRequisition;
import cn.ronghuanet.hr.requisition.query.HrRequisitionQuery;
import cn.ronghuanet.basic.base.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface HrRequisitionMapper extends BaseMapper<HrRequisition, HrRequisitionQuery, HrRequisition> {
}
