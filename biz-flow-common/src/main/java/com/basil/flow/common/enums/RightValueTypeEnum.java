package com.basil.flow.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 条件右值类型枚举
 */
@Getter
@AllArgsConstructor
public enum RightValueTypeEnum {

    STRING("String", "字符串"),
    NUMBER("Number", "数字"),
    ARRAY("Array", "数组");

    private final String code;
    private final String desc;

    public static RightValueTypeEnum fromCode(String code) {
        for (RightValueTypeEnum type : values()) {
            if (type.code.equals(code)) {
                return type;
            }
        }
        return STRING;
    }
}
