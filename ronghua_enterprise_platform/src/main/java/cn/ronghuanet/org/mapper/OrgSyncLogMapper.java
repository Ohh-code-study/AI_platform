package cn.ronghuanet.org.mapper;

import cn.ronghuanet.basic.base.BaseMapper;
import cn.ronghuanet.org.domain.OrgSyncLog;
import cn.ronghuanet.org.query.OrgSyncLogQuery;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface OrgSyncLogMapper extends BaseMapper<OrgSyncLog, OrgSyncLogQuery, OrgSyncLog> {
}
