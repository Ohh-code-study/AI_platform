package cn.ronghuanet.hr.contract.service;

import cn.ronghuanet.hr.contract.domain.HrContract;
import cn.ronghuanet.hr.contract.mapper.HrContractMapper;
import cn.ronghuanet.hr.contract.query.HrContractQuery;
import cn.ronghuanet.basic.base.BaseServiceImpl;
import cn.ronghuanet.basic.util.SnowflakeIdGenerator;
import org.springframework.stereotype.Service;

@Service
public class HrContractService
        extends BaseServiceImpl<HrContract, HrContractQuery, HrContract, HrContractMapper> {

    public HrContractService(HrContractMapper mapper, SnowflakeIdGenerator idGenerator) {
        super(mapper, idGenerator, HrContractQuery::new);
    }

    @Override
    protected String entityName() {
        return "合同";
    }
}
