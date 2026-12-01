package com.basil.flow.common.base.exception;

import com.basil.flow.common.base.model.BaseResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    @ExceptionHandler(AppException.class)
    public BaseResult<Void> handleAppException(AppException e) {
        log.warn("业务异常: code={}, message={}", e.getCode(), e.getErrorMsg());
        return BaseResult.fail(e.getCode(), e.getErrorMsg());
    }

    @ExceptionHandler(Exception.class)
    public BaseResult<Void> handleException(Exception e) {
        log.error("系统异常", e);
        return BaseResult.fail("系统异常，请稍后重试");
    }
}
