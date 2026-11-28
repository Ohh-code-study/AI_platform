package cn.ronghuanet.crm.common.context;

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

    public static String currentClientId() {
        LoginUser user = get();
        return user == null ? null : user.getClientId();
    }
}
