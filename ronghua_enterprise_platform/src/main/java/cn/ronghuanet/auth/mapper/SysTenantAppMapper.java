package cn.ronghuanet.auth.mapper;

import cn.ronghuanet.auth.domain.SysTenantApp;
import cn.ronghuanet.auth.query.SysTenantAppQuery;
import cn.ronghuanet.basic.base.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface SysTenantAppMapper extends BaseMapper<SysTenantApp, SysTenantAppQuery, SysTenantApp> {
}
