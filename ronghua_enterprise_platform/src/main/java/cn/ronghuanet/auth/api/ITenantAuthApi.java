package cn.ronghuanet.auth.api;

import java.util.List;

/**
 * 租户授权对外 Api：供组织域（租户入住、用户维护）使用。
 *
 * <p>org 只依赖本接口，不直接注入 auth 的 Mapper / Service；拆微服务时替换实现即可。</p>
 */
public interface ITenantAuthApi {

    /**
     * 为租户开通一批应用 → 写 sys_tenant_app。
     */
    void grantApps(Long tenantId, List<Long> appIds, Long operatorId);

    /**
     * 为用户追加一批角色 → 写 sys_user_role。
     */
    void grantRoles(Long tenantId, Long userId, List<Long> roleIds);

    /**
     * 覆盖用户的角色：null 表示不改；空数组表示清空。
     */
    void replaceRoles(Long tenantId, Long userId, List<Long> roleIds);

    /**
     * 查询用户已绑定的角色 ID。
     */
    List<Long> listRoleIds(Long userId);

    /**
     * 删除用户的全部角色关联。
     */
    void deleteUserRoles(Long userId);
}
