package cn.ronghuanet.basic.util;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.util.StringUtils;

/**
 * 密码编码工具：统一输出 {@code {bcrypt}$2a$...}，可直接交给
 * {@code DelegatingPasswordEncoder} 校验。
 */
public final class PasswordUtil {

    private static final BCryptPasswordEncoder ENCODER = new BCryptPasswordEncoder();

    private PasswordUtil() {
    }

    public static String encode(String rawPassword) {
        if (!StringUtils.hasText(rawPassword)) {
            return null;
        }
        String hash = ENCODER.encode(rawPassword);
        return hash.startsWith("{") ? hash : "{bcrypt}" + hash;
    }

    /**
     * 校验密码；兼容库中历史裸 BCrypt（$2a$…）和明文（noop）。
     */
    public static boolean matches(String rawPassword, String encodedPassword) {
        if (!StringUtils.hasText(rawPassword) || !StringUtils.hasText(encodedPassword)) {
            return false;
        }
        String encoded = encodedPassword.trim();
        if (encoded.startsWith("{")) {
            String hash = encoded.substring(encoded.indexOf('}') + 1);
            return ENCODER.matches(rawPassword, hash);
        }
        if (encoded.startsWith("$2a$") || encoded.startsWith("$2b$") || encoded.startsWith("$2y$")) {
            return ENCODER.matches(rawPassword, encoded);
        }
        return rawPassword.equals(encoded);
    }
}
