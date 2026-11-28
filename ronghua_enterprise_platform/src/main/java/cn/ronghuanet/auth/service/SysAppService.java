package cn.ronghuanet.auth.service;

import cn.ronghuanet.auth.domain.SysApp;
import cn.ronghuanet.auth.dto.AppCreateResult;
import cn.ronghuanet.auth.query.SysAppQuery;
import cn.ronghuanet.basic.base.BaseService;

import java.util.List;

public interface SysAppService extends BaseService<SysApp, SysAppQuery, SysApp> {

    List<SysApp> list(SysAppQuery query);

    /**
     * 创建应用：生成 app_key / app_secret，返回仅此一次的明文密钥。
     */
    AppCreateResult create(SysApp app);
}
