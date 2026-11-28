package cn.ronghuanet.org.mapper;

import cn.ronghuanet.basic.base.BaseMapper;
import cn.ronghuanet.org.domain.OrgUserIdentity;
import cn.ronghuanet.org.query.OrgUserIdentityQuery;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface OrgUserIdentityMapper extends BaseMapper<OrgUserIdentity, OrgUserIdentityQuery, OrgUserIdentity> {
}
