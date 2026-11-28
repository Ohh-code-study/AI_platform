package cn.ronghuanet.org.mapper;

import cn.ronghuanet.basic.base.BaseMapper;
import cn.ronghuanet.org.domain.OrgSyncConfig;
import cn.ronghuanet.org.query.OrgSyncConfigQuery;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface OrgSyncConfigMapper extends BaseMapper<OrgSyncConfig, OrgSyncConfigQuery, OrgSyncConfig> {
}
