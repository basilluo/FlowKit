package com.basil.flow.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 条件组逻辑类型枚举
 */
@Getter
@AllArgsConstructor
public enum ConditionLogicTypeEnum {

    AND("AND", "且", "所有条件都满足"),
    OR("OR", "或", "任一条件满足"),
    NOT("NOT", "非", "取反");

    private final String code;
    private final String name;
    private final String desc;

    public static ConditionLogicTypeEnum fromCode(String code) {
        for (ConditionLogicTypeEnum type : values()) {
            if (type.code.equals(code)) {
                return type;
            }
        }
        return AND;
    }
}
