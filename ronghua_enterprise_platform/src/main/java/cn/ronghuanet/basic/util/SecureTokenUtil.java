package cn.ronghuanet.basic.util;

import java.security.SecureRandom;
import java.util.Base64;

/**
 * 安全随机串工具：生成 app_key / app_secret，以及后续 SSO 的临时凭证。
 *
 * <p>使用 {@link SecureRandom} + Base64 URL 无 padding，可直接放入 URL / 配置。</p>
 */
public final class SecureTokenUtil {

    /** SecureRandom 线程安全，全进程共用一个实例。 */
    private static final SecureRandom RANDOM = new SecureRandom();

    private SecureTokenUtil() {
    }

    /**
     * 生成 URL 安全、无 padding 的随机串。
     *
     * @param byteLen 随机字节数（不是最终字符串长度）；12 约 16 字符，32 约 43 字符
     */
    public static String urlSafe(int byteLen) {
        if (byteLen <= 0) {
            throw new IllegalArgumentException("byteLen 必须大于 0");
        }
        byte[] buf = new byte[byteLen];
        RANDOM.nextBytes(buf);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(buf);
    }
}
