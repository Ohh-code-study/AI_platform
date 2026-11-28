package cn.ronghuanet.org.mapper;

import cn.ronghuanet.basic.base.BaseMapper;
import cn.ronghuanet.org.domain.OrgEmployee;
import cn.ronghuanet.org.query.OrgEmployeeQuery;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface OrgEmployeeMapper extends BaseMapper<OrgEmployee, OrgEmployeeQuery, OrgEmployee> {
}
