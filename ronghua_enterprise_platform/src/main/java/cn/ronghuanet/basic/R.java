package cn.ronghuanet.basic;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 统一返回体（参考若依 AjaxResult）：{ code, msg, data }。
 * <p>code = 200 成功，400 参数/业务错误，404 资源不存在，500 系统异常。</p>
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "统一返回体")
public class R<T> implements Serializable {

    private static final long serialVersionUID = 1L;

    public static final int SUCCESS_CODE = 200;
    public static final int BAD_REQUEST_CODE = 400;
    public static final int UNAUTHORIZED_CODE = 401;
    public static final int FORBIDDEN_CODE = 403;
    public static final int NOT_FOUND_CODE = 404;
    public static final int ERROR_CODE = 500;

    @Schema(description = "状态码：200成功，400参数错误，404不存在，500系统异常", example = "200")
    private Integer code;

    @Schema(description = "提示信息", example = "ok")
    private String msg;

    @Schema(description = "业务数据")
    private T data;

    public static <T> R<T> ok() {
        return new R<>(SUCCESS_CODE, "ok", null);
    }

    public static <T> R<T> ok(T data) {
        return new R<>(SUCCESS_CODE, "ok", data);
    }

    public static <T> R<T> ok(String msg, T data) {
        return new R<>(SUCCESS_CODE, msg, data);
    }

    public static <T> R<T> fail(String msg) {
        return new R<>(ERROR_CODE, msg, null);
    }

    public static <T> R<T> fail(Integer code, String msg) {
        return new R<>(code, msg, null);
    }
}
