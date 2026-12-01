package com.basil.flow.common.base.exception;

import com.basil.flow.common.base.model.SystemState;
import lombok.Getter;

@Getter
public class AppException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    private final Integer code;
    private final String errorMsg;

    public AppException(SystemState systemState) {
        super(systemState.getMessage());
        this.code = systemState.getCode();
        this.errorMsg = systemState.getMessage();
    }

    public AppException(SystemState systemState, String message) {
        super(message);
        this.code = systemState.getCode();
        this.errorMsg = message;
    }
}
