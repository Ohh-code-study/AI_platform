package cn.ronghuanet.crm.common;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "统一返回体")
public class R<T> implements Serializable {

    public static final int SUCCESS_CODE = 200;
    public static final int UNAUTHORIZED_CODE = 401;
    public static final int FORBIDDEN_CODE = 403;
    public static final int NOT_FOUND_CODE = 404;
    public static final int ERROR_CODE = 500;

    private Integer code;
    private String msg;
    private T data;

    public static <T> R<T> ok() {
        return new R<>(SUCCESS_CODE, "ok", null);
    }

    public static <T> R<T> ok(T data) {
        return new R<>(SUCCESS_CODE, "ok", data);
    }

    public static <T> R<T> fail(int code, String msg) {
        return new R<>(code, msg, null);
    }
}
