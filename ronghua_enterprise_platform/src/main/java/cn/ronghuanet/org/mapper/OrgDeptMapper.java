package cn.ronghuanet.org.mapper;

import cn.ronghuanet.basic.base.BaseMapper;
import cn.ronghuanet.org.domain.OrgDept;
import cn.ronghuanet.org.query.OrgDeptQuery;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface OrgDeptMapper extends BaseMapper<OrgDept, OrgDeptQuery, OrgDept> {

    List<OrgDept> selectList(OrgDeptQuery query);
}
