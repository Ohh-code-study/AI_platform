package cn.ronghuanet.basic.constants;

/**
 * 跨模块共享的状态常量。
 */
public final class CommonConstants {

    private CommonConstants() {
    }

    /** 账号：正常 */
    public static final Integer USER_STATUS_NORMAL = 1;
    /** 账号：待激活 / 待审核 */
    public static final Integer USER_STATUS_PENDING = 2;

    /** 租户：启用 */
    public static final Integer TENANT_STATUS_NORMAL = 1;
    /** 租户：待审核 */
    public static final Integer TENANT_STATUS_AUDITING = 2;
    /** 租户：驳回 */
    public static final Integer TENANT_STATUS_REJECTED = 4;

    /** 身份来源：本地账号密码 */
    public static final String IDENTITY_PROVIDER_LOCAL = "local";
}
