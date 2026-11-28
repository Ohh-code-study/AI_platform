package cn.ronghuanet.auth.mapper;

import cn.ronghuanet.auth.domain.SysLoginLog;
import cn.ronghuanet.auth.query.SysLoginLogQuery;
import cn.ronghuanet.basic.base.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface SysLoginLogMapper extends BaseMapper<SysLoginLog, SysLoginLogQuery, SysLoginLog> {
}
