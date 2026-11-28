package cn.ronghuanet.basic.context;

/**
 * 请求级登录用户上下文。
 *
 * <p>由 AuthInterceptor 在请求入口写入，afterCompletion 必须 clear，避免线程复用串数据。</p>
 */
public final class UserContext {

    private static final ThreadLocal<LoginUser> HOLDER = new ThreadLocal<>();

    private UserContext() {
    }

    public static void set(LoginUser user) {
        HOLDER.set(user);
    }

    public static LoginUser get() {
        return HOLDER.get();
    }

    public static void clear() {
        HOLDER.remove();
    }

    public static Long currentUserId() {
        LoginUser user = get();
        return user == null ? null : user.getUserId();
    }

    public static Long currentTenantId() {
        LoginUser user = get();
        return user == null ? null : user.getTenantId();
    }

    public static String currentUsername() {
        LoginUser user = get();
        return user == null ? null : user.getUsername();
    }

    public static String currentRealm() {
        LoginUser user = get();
        return user == null ? null : user.getRealm();
    }

    public static String currentClientId() {
        LoginUser user = get();
        return user == null ? null : user.getClientId();
    }

    public static String currentSid() {
        LoginUser user = get();
        return user == null ? null : user.getSid();
    }

    /** 平台租户 0 或没有上下文时视为平台视角，不做租户强制过滤。 */
    public static boolean isPlatform() {
        Long tenantId = currentTenantId();
        return tenantId == null || tenantId == 0L;
    }
}
