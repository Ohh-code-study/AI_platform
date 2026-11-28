package cn.ronghuanet.org.impl;

import cn.ronghuanet.basic.BusinessException;
import cn.ronghuanet.basic.base.BaseServiceImpl;
import cn.ronghuanet.basic.util.SnowflakeIdGenerator;
import cn.ronghuanet.org.domain.OrgDept;
import cn.ronghuanet.org.mapper.OrgDeptMapper;
import cn.ronghuanet.org.query.OrgDeptQuery;
import cn.ronghuanet.org.service.OrgDeptService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class OrgDeptServiceImpl
        extends BaseServiceImpl<OrgDept, OrgDeptQuery, OrgDept, OrgDeptMapper>
        implements OrgDeptService {

    public OrgDeptServiceImpl(OrgDeptMapper mapper, SnowflakeIdGenerator idGenerator) {
        super(mapper, idGenerator, OrgDeptQuery::new);
    }

    @Override
    protected String entityName() {
        return "部门";
    }

    @Override
    public List<OrgDept> list(OrgDeptQuery query) {
        return mapper.selectList(query == null ? new OrgDeptQuery() : query);
    }

    @Override
    protected void applyInsertDefaults(OrgDept entity) {
        super.applyInsertDefaults(entity);
        if (entity.getParentId() == null) {
            entity.setParentId(0L);
        }
        if (entity.getAncestors() == null) {
            entity.setAncestors(buildAncestors(entity.getParentId(), null));
        }
        if (entity.getSource() == null) {
            entity.setSource("local");
        }
        if (entity.getSort() == null) {
            entity.setSort(0);
        }
        if (entity.getStatus() == null) {
            entity.setStatus(1);
        }
    }

    @Override
    protected void beforeUpdate(OrgDept entity) {
        if (entity.getParentId() != null) {
            entity.setAncestors(buildAncestors(entity.getParentId(), entity.getId()));
        }
    }

    /**
     * 根据上级部门计算祖级路径：根部门为 "0"，子部门为 "父级 ancestors,父级ID"。
     * 基础 CRUD 范围内只保证当前节点正确；移动带下级的部门时，下级 ancestors 需要另行维护。
     */
    private String buildAncestors(Long parentId, Long selfId) {
        if (parentId == null || parentId == 0L) {
            return "0";
        }
        if (parentId.equals(selfId)) {
            throw new BusinessException("上级部门不能是自己");
        }
        OrgDept parent = mapper.selectById(parentId);
        if (parent == null) {
            throw new BusinessException("上级部门不存在");
        }
        String ancestors = parent.getAncestors() + "," + parentId;
        if (selfId != null && ("," + ancestors + ",").contains("," + selfId + ",")) {
            throw new BusinessException("不能把部门移动到自己的下级部门");
        }
        return ancestors;
    }
}
