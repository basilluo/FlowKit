package com.basil.flow.common.base.exception;

import com.basil.flow.common.base.model.SystemState;

import java.util.Collection;

public class BusinessAssert {

    private BusinessAssert() {}

    public static void isTrue(boolean expression, SystemState errorEnum) {
        if (!expression) {
            throw new AppException(errorEnum);
        }
    }

    public static void isTrue(boolean expression, SystemState errorEnum, String message) {
        if (!expression) {
            throw new AppException(errorEnum, message);
        }
    }

    public static void notNull(Object object, SystemState errorEnum) {
        if (object == null) {
            throw new AppException(errorEnum);
        }
    }

    public static void notEmpty(Collection<?> collection, SystemState errorEnum) {
        if (collection == null || collection.isEmpty()) {
            throw new AppException(errorEnum);
        }
    }
}
