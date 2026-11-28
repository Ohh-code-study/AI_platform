package cn.ronghuanet.org.impl;

import cn.ronghuanet.auth.api.ITenantAuthApi;
import cn.ronghuanet.auth.service.TenantAppProvisionService;
import cn.ronghuanet.basic.BusinessException;
import cn.ronghuanet.basic.R;
import cn.ronghuanet.basic.base.BaseServiceImpl;
import cn.ronghuanet.basic.constants.CommonConstants;
import cn.ronghuanet.basic.ratelimit.ApplyRateLimiter;
import cn.ronghuanet.basic.util.SnowflakeIdGenerator;
import cn.ronghuanet.org.domain.OrgDept;
import cn.ronghuanet.org.domain.OrgEmployee;
import cn.ronghuanet.org.domain.OrgTenant;
import cn.ronghuanet.org.domain.OrgUser;
import cn.ronghuanet.org.domain.OrgUserIdentity;
import cn.ronghuanet.org.dto.TenantApplyProgressVO;
import cn.ronghuanet.org.dto.TenantAuditDTO;
import cn.ronghuanet.org.dto.TenantOnboardDTO;
import cn.ronghuanet.org.mapper.OrgTenantMapper;
import cn.ronghuanet.org.mapper.OrgUserMapper;
import cn.ronghuanet.org.mq.TenantAuditNotifier;
import cn.ronghuanet.org.query.OrgTenantQuery;
import cn.ronghuanet.org.service.OrgDeptService;
import cn.ronghuanet.org.service.OrgEmployeeService;
import cn.ronghuanet.org.service.OrgTenantService;
import cn.ronghuanet.org.service.OrgUserIdentityService;
import cn.ronghuanet.org.service.OrgUserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 租户服务：在通用 CRUD 基础上补充「平台代开 / 企业自助 / 审核」入驻业务。
 *
 * <p>跨模块授权只依赖 {@link ITenantAuthApi}，不注入 auth 的 Mapper / Service。</p>
 */
@Slf4j
@Service
public class OrgTenantServiceImpl
        extends BaseServiceImpl<OrgTenant, OrgTenantQuery, OrgTenant, OrgTenantMapper>
        implements OrgTenantService {

    private final OrgUserMapper orgUserMapper;
    private final OrgDeptService orgDeptService;
    private final OrgUserService orgUserService;
    private final OrgEmployeeService orgEmployeeService;
    private final OrgUserIdentityService orgUserIdentityService;
    private final ITenantAuthApi tenantAuthApi;
    private final TenantAppProvisionService tenantAppProvisionService;
    private final TenantAuditNotifier tenantAuditNotifier;
    private final ApplyRateLimiter applyRateLimiter;

    public OrgTenantServiceImpl(OrgTenantMapper mapper,
                                SnowflakeIdGenerator idGenerator,
                                OrgUserMapper orgUserMapper,
                                OrgDeptService orgDeptService,
                                OrgUserService orgUserService,
                                OrgEmployeeService orgEmployeeService,
                                OrgUserIdentityService orgUserIdentityService,
                                ITenantAuthApi tenantAuthApi,
                                TenantAppProvisionService tenantAppProvisionService,
                                TenantAuditNotifier tenantAuditNotifier,
                                ApplyRateLimiter applyRateLimiter) {
        super(mapper, idGenerator, OrgTenantQuery::new);
        this.orgUserMapper = orgUserMapper;
        this.orgDeptService = orgDeptService;
        this.orgUserService = orgUserService;
        this.orgEmployeeService = orgEmployeeService;
        this.orgUserIdentityService = orgUserIdentityService;
        this.tenantAuthApi = tenantAuthApi;
        this.tenantAppProvisionService = tenantAppProvisionService;
        this.tenantAuditNotifier = tenantAuditNotifier;
        this.applyRateLimiter = applyRateLimiter;
    }

    @Override
    protected String entityName() {
        return "租户";
    }

    @Override
    protected void applyInsertDefaults(OrgTenant entity) {
        super.applyInsertDefaults(entity);
        if (entity.getPackageCode() == null) {
            entity.setPackageCode("basic");
        }
        if (entity.getUserLimit() == null) {
            entity.setUserLimit(50);
        }
        if (entity.getAiQuota() == null) {
            entity.setAiQuota(0L);
        }
        if (entity.getStatus() == null) {
            entity.setStatus(CommonConstants.TENANT_STATUS_NORMAL);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public OrgTenant onboard(TenantOnboardDTO dto) {
        return doOnboard(dto, CommonConstants.TENANT_STATUS_NORMAL,
                CommonConstants.USER_STATUS_NORMAL, true);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public OrgTenant apply(TenantOnboardDTO dto, String clientIp) {
        checkOnboardParam(dto);
        checkApplyParam(dto);
        // 防刷：同一 IP 1 分钟一次；同一租户编码 / 手机号 10 分钟一次
        applyRateLimiter.check(clientIp, dto.getTenantCode(), dto.getContactPhone());
        return doOnboard(dto, CommonConstants.TENANT_STATUS_AUDITING,
                CommonConstants.USER_STATUS_PENDING, false);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public OrgTenant audit(Long id, TenantAuditDTO dto) {
        OrgTenant tenant = getById(id);
        if (!CommonConstants.TENANT_STATUS_AUDITING.equals(tenant.getStatus())) {
            throw new BusinessException("仅待审核的租户可以审核");
        }

        boolean approved = Boolean.TRUE.equals(dto.getApproved());
        tenant.setStatus(approved
                ? CommonConstants.TENANT_STATUS_NORMAL
                : CommonConstants.TENANT_STATUS_REJECTED);
        update(tenant);

        if (approved) {
            OrgUser admin = orgUserMapper.selectPendingAdminByTenantId(tenant.getId());
            if (admin == null) {
                log.warn("租户[{}]审核通过，但未找到待启用的超管账号", tenant.getId());
            } else {
                admin.setStatus(CommonConstants.USER_STATUS_NORMAL);
                orgUserMapper.update(admin);
                tenantAppProvisionService.provisionTenant(tenant.getId());
            }
        }

        // 通知失败只打日志，不影响审核结果
        tenantAuditNotifier.notifyAudited(tenant, dto);
        return tenant;
    }

    @Override
    public TenantApplyProgressVO applyProgress(String tenantCode) {
        if (!StringUtils.hasText(tenantCode)) {
            throw new BusinessException("租户编码不能为空");
        }
        OrgTenant tenant = mapper.selectByTenantCode(tenantCode.trim());
        if (tenant == null) {
            throw new BusinessException(R.NOT_FOUND_CODE, "申请记录不存在");
        }
        TenantApplyProgressVO vo = new TenantApplyProgressVO();
        vo.setTenantCode(tenant.getTenantCode());
        vo.setTenantName(tenant.getTenantName());
        vo.setStatus(tenant.getStatus());
        vo.setStatusText(statusText(tenant.getStatus()));
        vo.setCreateTime(tenant.getCreateTime());
        return vo;
    }

    /**
     * 入驻共用内核：一次事务写 5 张组织表，必要时再走 Api 授权。
     */
    private OrgTenant doOnboard(TenantOnboardDTO dto, Integer tenantStatus,
                                Integer accountStatus, boolean grantAccess) {
        checkOnboardParam(dto);
        String tenantCode = dto.getTenantCode().trim();
        String adminUsername = dto.getAdminUsername().trim();

        if (mapper.selectByTenantCode(tenantCode) != null) {
            throw new BusinessException("租户编码已存在，请更换后重试");
        }

        LocalDateTime now = LocalDateTime.now();

        // ① 租户
        OrgTenant tenant = new OrgTenant();
        tenant.setTenantCode(tenantCode);
        tenant.setTenantName(dto.getTenantName().trim());
        tenant.setContactName(dto.getContactName());
        tenant.setContactPhone(dto.getContactPhone());
        tenant.setPackageCode(dto.getPackageCode());
        tenant.setUserLimit(dto.getUserLimit());
        tenant.setAiQuota(dto.getAiQuota());
        tenant.setExpireTime(dto.getExpireTime());
        tenant.setStatus(tenantStatus);
        insert(tenant);

        // ② 根部门
        OrgDept dept = new OrgDept();
        dept.setTenantId(tenant.getId());
        dept.setParentId(0L);
        dept.setDeptName(StringUtils.hasText(dto.getDeptName())
                ? dto.getDeptName().trim()
                : tenant.getTenantName());
        dept.setSource("local");
        dept.setStatus(1);
        orgDeptService.insert(dept);

        // ③ 超管账号
        if (orgUserMapper.selectByTenantIdAndUsername(tenant.getId(), adminUsername) != null) {
            throw new BusinessException("该租户下登录名已存在");
        }
        OrgUser admin = new OrgUser();
        admin.setTenantId(tenant.getId());
        admin.setUsername(adminUsername);
        admin.setNickname(adminUsername);
        admin.setPassword(dto.getAdminPassword());
        admin.setDeptId(dept.getId());
        admin.setUserType(1);
        admin.setStatus(accountStatus);
        if (StringUtils.hasText(dto.getAdminPassword())) {
            admin.setPwdUpdateTime(now);
        }
        // OrgUserService 内部负责 BCrypt 加密
        orgUserService.insert(admin);

        // ④ 员工档案
        OrgEmployee employee = new OrgEmployee();
        employee.setTenantId(tenant.getId());
        employee.setUserId(admin.getId());
        employee.setDeptId(dept.getId());
        employee.setEmpNo(StringUtils.hasText(dto.getEmpNo())
                ? dto.getEmpNo().trim()
                : adminUsername);
        employee.setPosition(StringUtils.hasText(dto.getPosition())
                ? dto.getPosition().trim()
                : "超级管理员");
        employee.setJobLevel(dto.getJobLevel());
        employee.setHireDate(LocalDate.now());
        employee.setEmployStatus(2);
        employee.setSource("local");
        orgEmployeeService.insert(employee);

        // ⑤ 本地身份
        OrgUserIdentity identity = new OrgUserIdentity();
        identity.setTenantId(tenant.getId());
        identity.setUserId(admin.getId());
        identity.setProvider(CommonConstants.IDENTITY_PROVIDER_LOCAL);
        identity.setOpenId(adminUsername);
        orgUserIdentityService.insert(identity);

        // ⑥⑦ 跨模块授权，只走 Api
        if (grantAccess) {
            tenantAuthApi.grantApps(tenant.getId(), dto.getAppIds(), 1L);
            tenantAuthApi.grantRoles(tenant.getId(), admin.getId(), dto.getRoleIds());
        }
        return tenant;
    }

    private void checkOnboardParam(TenantOnboardDTO dto) {
        if (dto == null) {
            throw new BusinessException("入驻参数不能为空");
        }
        if (!StringUtils.hasText(dto.getTenantCode())) {
            throw new BusinessException("租户编码不能为空");
        }
        if (!StringUtils.hasText(dto.getTenantName())) {
            throw new BusinessException("企业名称不能为空");
        }
        if (!StringUtils.hasText(dto.getAdminUsername())) {
            throw new BusinessException("超管登录名不能为空");
        }
        if (StringUtils.hasText(dto.getAdminPassword()) && dto.getAdminPassword().length() < 6) {
            throw new BusinessException("初始密码至少 6 位");
        }
    }

    private void checkApplyParam(TenantOnboardDTO dto) {
        if (!StringUtils.hasText(dto.getAdminPassword())) {
            throw new BusinessException("自助申请必须设置超管初始密码");
        }
        if (dto.getAdminPassword().length() < 6) {
            throw new BusinessException("初始密码至少 6 位");
        }
    }

    private String statusText(Integer status) {
        if (CommonConstants.TENANT_STATUS_NORMAL.equals(status)) {
            return "已通过，账号已启用";
        }
        if (CommonConstants.TENANT_STATUS_AUDITING.equals(status)) {
            return "待审核";
        }
        if (CommonConstants.TENANT_STATUS_REJECTED.equals(status)) {
            return "已驳回";
        }
        return "未知状态";
    }
}
