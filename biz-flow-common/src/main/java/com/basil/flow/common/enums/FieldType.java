package com.basil.flow.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 字段数据类型枚举
 */
@Getter
@AllArgsConstructor
public enum FieldType {
    STRING("STRING", "字符串"),
    NUMBER("NUMBER", "数字"),
    DATE("DATE", "日期"),
    BOOLEAN("BOOLEAN", "布尔"),
    ENUM("ENUM", "枚举");

    private final String code;
    private final String desc;

    public static FieldType fromCode(String code) {
        for (FieldType type : values()) {
            if (type.code.equals(code)) {
                return type;
            }
        }
        return STRING;
    }
}
