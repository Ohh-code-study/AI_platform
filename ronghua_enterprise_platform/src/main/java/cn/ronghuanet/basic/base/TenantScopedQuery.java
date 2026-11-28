package cn.ronghuanet.basic.base;

/**
 * 可按租户过滤的查询条件。
 *
 * <p>非平台用户（UserContext.tenantId &gt; 0）在通用 Service 分页时会强制覆盖 tenantId。</p>
 */
public interface TenantScopedQuery {

    Long getTenantId();

    void setTenantId(Long tenantId);
}
