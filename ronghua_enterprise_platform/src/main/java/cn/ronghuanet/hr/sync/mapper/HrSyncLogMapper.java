package cn.ronghuanet.hr.sync.mapper;

import cn.ronghuanet.hr.sync.domain.HrSyncLog;
import cn.ronghuanet.hr.sync.query.HrSyncLogQuery;
import cn.ronghuanet.basic.base.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface HrSyncLogMapper extends BaseMapper<HrSyncLog, HrSyncLogQuery, HrSyncLog> {
}
