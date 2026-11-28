package cn.ronghuanet.basic;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

/**
 * 全局异常处理：所有异常都转换成统一的 { code, msg, data }。
 * <p>HTTP 状态码统一为 200，业务结果看响应体里的 code。</p>
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(BusinessException.class)
    public R<Void> handleBusinessException(BusinessException e) {
        log.warn("业务异常: code={}, msg={}", e.getCode(), e.getMessage());
        return R.fail(e.getCode(), e.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public R<Void> handleMethodArgumentNotValidException(MethodArgumentNotValidException e) {
        return R.fail(R.BAD_REQUEST_CODE, firstError(e));
    }

    @ExceptionHandler(BindException.class)
    public R<Void> handleBindException(BindException e) {
        return R.fail(R.BAD_REQUEST_CODE, firstError(e));
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public R<Void> handleConstraintViolationException(ConstraintViolationException e) {
        String msg = e.getConstraintViolations().stream()
                .findFirst()
                .map(violation -> violation.getMessage())
                .orElse("参数校验失败");
        return R.fail(R.BAD_REQUEST_CODE, msg);
    }

    @ExceptionHandler({
            HttpMessageNotReadableException.class,
            MissingServletRequestParameterException.class,
            MethodArgumentTypeMismatchException.class,
            HttpMediaTypeNotSupportedException.class
    })
    public R<Void> handleBadRequestException(Exception e) {
        log.warn("请求参数/格式错误: {}", e.getMessage());
        return R.fail(R.BAD_REQUEST_CODE, "请求参数或请求体格式错误");
    }

    @ExceptionHandler(DuplicateKeyException.class)
    public R<Void> handleDuplicateKeyException(DuplicateKeyException e) {
        log.warn("唯一键冲突: {}", e.getMostSpecificCause().getMessage());
        return R.fail(R.BAD_REQUEST_CODE, "数据已存在，请检查用户名、手机号、编码等唯一字段");
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public R<Void> handleDataIntegrityViolationException(DataIntegrityViolationException e) {
        log.warn("数据完整性约束冲突: {}", e.getMostSpecificCause().getMessage());
        return R.fail(R.BAD_REQUEST_CODE, "数据不符合数据库约束，请检查必填字段、外键或唯一字段");
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public R<Void> handleNoResourceFoundException(NoResourceFoundException e) {
        return R.fail(R.NOT_FOUND_CODE, "接口不存在：" + e.getResourcePath());
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public R<Void> handleHttpRequestMethodNotSupportedException(HttpRequestMethodNotSupportedException e) {
        return R.fail(405, "请求方式不支持：" + e.getMethod());
    }

    @ExceptionHandler(Exception.class)
    public R<Void> handleException(Exception e, HttpServletRequest request) {
        log.error("系统异常，uri={}", request.getRequestURI(), e);
        return R.fail(R.ERROR_CODE, "系统繁忙，请稍后重试");
    }

    private String firstError(BindException e) {
        FieldError fieldError = e.getBindingResult().getFieldError();
        if (fieldError == null || fieldError.getDefaultMessage() == null) {
            return "参数校验失败";
        }
        return fieldError.getDefaultMessage();
    }
}
