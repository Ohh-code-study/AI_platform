package cn.ronghuanet.hr.requisition.service;

import cn.ronghuanet.hr.requisition.domain.HrRequisition;
import cn.ronghuanet.hr.requisition.mapper.HrRequisitionMapper;
import cn.ronghuanet.hr.requisition.query.HrRequisitionQuery;
import cn.ronghuanet.basic.base.BaseServiceImpl;
import cn.ronghuanet.basic.util.SnowflakeIdGenerator;
import org.springframework.stereotype.Service;

@Service
public class HrRequisitionService
        extends BaseServiceImpl<HrRequisition, HrRequisitionQuery, HrRequisition, HrRequisitionMapper> {

    public HrRequisitionService(HrRequisitionMapper mapper, SnowflakeIdGenerator idGenerator) {
        super(mapper, idGenerator, HrRequisitionQuery::new);
    }

    @Override
    protected String entityName() {
        return "招聘需求";
    }
}
