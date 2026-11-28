package cn.ronghuanet.org.service;

import cn.ronghuanet.basic.base.BaseService;
import cn.ronghuanet.org.domain.OrgDept;
import cn.ronghuanet.org.query.OrgDeptQuery;

import java.util.List;

public interface OrgDeptService extends BaseService<OrgDept, OrgDeptQuery, OrgDept> {

    List<OrgDept> list(OrgDeptQuery query);
}
