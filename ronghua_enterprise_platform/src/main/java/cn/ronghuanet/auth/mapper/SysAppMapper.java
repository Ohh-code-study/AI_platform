package cn.ronghuanet.auth.mapper;

import cn.ronghuanet.auth.domain.SysApp;
import cn.ronghuanet.auth.query.SysAppQuery;
import cn.ronghuanet.basic.base.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface SysAppMapper extends BaseMapper<SysApp, SysAppQuery, SysApp> {

    List<SysApp> selectList(SysAppQuery query);
}
