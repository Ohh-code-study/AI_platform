package cn.ronghuanet.basic;

/**
 * 业务异常，由全局异常处理器统一转换为 { code, msg, data }。
 */
public class BusinessException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    private final Integer code;

    public BusinessException(String message) {
        this(R.BAD_REQUEST_CODE, message);
    }

    public BusinessException(Integer code, String message) {
        super(message);
        this.code = code;
    }

    public Integer getCode() {
        return code;
    }
}
