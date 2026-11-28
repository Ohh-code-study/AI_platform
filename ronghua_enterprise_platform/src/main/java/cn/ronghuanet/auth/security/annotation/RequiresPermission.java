package cn.ronghuanet.auth.security.annotation;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 必须拥有指定权限码；优先于仅按 URL 匹配。
 *
 * <p>方法上的注解优先于类上的注解。</p>
 */
@Target({ElementType.TYPE, ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface RequiresPermission {

    /** 权限码，如 system:tenant:audit */
    String value();

    /** 权限名称（用于扫描登记），为空时取权限码 */
    String name() default "";
}
