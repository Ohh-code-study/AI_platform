package cn.ronghuanet.org.service;

import cn.ronghuanet.basic.base.BaseService;
import cn.ronghuanet.org.domain.OrgTenant;
import cn.ronghuanet.org.dto.TenantApplyProgressVO;
import cn.ronghuanet.org.dto.TenantAuditDTO;
import cn.ronghuanet.org.dto.TenantOnboardDTO;
import cn.ronghuanet.org.query.OrgTenantQuery;

public interface OrgTenantService extends BaseService<OrgTenant, OrgTenantQuery, OrgTenant> {

    /**
     * 平台代开：租户、根部门、超管、员工、本地身份一次写入，并当场授权。
     */
    OrgTenant onboard(TenantOnboardDTO dto);

    /**
     * 企业自助申请：组织数据待审核，不做授权。
     *
     * @param clientIp 客户端 IP，用于防刷
     */
    OrgTenant apply(TenantOnboardDTO dto, String clientIp);

    /**
     * 运营审核：通过则启用租户与超管；驳回则租户置为 4。
     */
    OrgTenant audit(Long id, TenantAuditDTO dto);

    /**
     * 自助申请进度查询。
     */
    TenantApplyProgressVO applyProgress(String tenantCode);
}
