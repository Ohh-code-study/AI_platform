package cn.ronghuanet.auth.mapper;

import cn.ronghuanet.auth.domain.SysAuditLog;
import cn.ronghuanet.auth.query.SysAuditLogQuery;
import cn.ronghuanet.basic.base.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface SysAuditLogMapper extends BaseMapper<SysAuditLog, SysAuditLogQuery, SysAuditLog> {
}
