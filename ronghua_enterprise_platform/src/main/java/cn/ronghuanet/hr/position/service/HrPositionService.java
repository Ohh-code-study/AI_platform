package cn.ronghuanet.hr.position.service;

import cn.ronghuanet.hr.position.domain.HrPosition;
import cn.ronghuanet.hr.position.mapper.HrPositionMapper;
import cn.ronghuanet.hr.position.query.HrPositionQuery;
import cn.ronghuanet.basic.base.BaseServiceImpl;
import cn.ronghuanet.basic.util.SnowflakeIdGenerator;
import org.springframework.stereotype.Service;

@Service
public class HrPositionService
        extends BaseServiceImpl<HrPosition, HrPositionQuery, HrPosition, HrPositionMapper> {

    public HrPositionService(HrPositionMapper mapper, SnowflakeIdGenerator idGenerator) {
        super(mapper, idGenerator, HrPositionQuery::new);
    }

    @Override
    protected String entityName() {
        return "岗位";
    }
}
