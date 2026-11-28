package cn.ronghuanet.basic.base;

/**
 * 租户隔离实体公共契约。
 *
 * <p>带 {@code tenant_id} 列的业务实体实现本接口，通用 Service 即可在新增时统一补齐
 * 默认租户。平台级租户表 {@code org_tenant} 本身没有租户列，只实现 {@link BaseEntity}。</p>
 */
public interface TenantEntity extends BaseEntity {

    Long getTenantId();

    void setTenantId(Long tenantId);
}
