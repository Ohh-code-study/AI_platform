package cn.ronghuanet.org.impl;

import cn.ronghuanet.basic.base.BaseServiceImpl;
import cn.ronghuanet.basic.util.SnowflakeIdGenerator;
import cn.ronghuanet.org.domain.OrgEmployee;
import cn.ronghuanet.org.mapper.OrgEmployeeMapper;
import cn.ronghuanet.org.query.OrgEmployeeQuery;
import cn.ronghuanet.org.service.OrgEmployeeService;
import org.springframework.stereotype.Service;

@Service
public class OrgEmployeeServiceImpl
        extends BaseServiceImpl<OrgEmployee, OrgEmployeeQuery, OrgEmployee, OrgEmployeeMapper>
        implements OrgEmployeeService {

    public OrgEmployeeServiceImpl(OrgEmployeeMapper mapper, SnowflakeIdGenerator idGenerator) {
        super(mapper, idGenerator, OrgEmployeeQuery::new);
    }

    @Override
    protected String entityName() {
        return "员工";
    }

    @Override
    protected void applyInsertDefaults(OrgEmployee entity) {
        super.applyInsertDefaults(entity);
        if (entity.getEmployStatus() == null) {
            entity.setEmployStatus(2);
        }
        if (entity.getSource() == null) {
            entity.setSource("local");
        }
    }
}
