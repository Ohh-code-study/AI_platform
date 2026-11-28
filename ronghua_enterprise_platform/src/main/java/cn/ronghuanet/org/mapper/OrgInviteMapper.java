package cn.ronghuanet.org.mapper;

import cn.ronghuanet.basic.base.BaseMapper;
import cn.ronghuanet.org.domain.OrgInvite;
import cn.ronghuanet.org.query.OrgInviteQuery;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface OrgInviteMapper extends BaseMapper<OrgInvite, OrgInviteQuery, OrgInvite> {
}
