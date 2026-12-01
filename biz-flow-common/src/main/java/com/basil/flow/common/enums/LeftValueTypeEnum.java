package com.basil.flow.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 条件左值类型枚举
 */
@Getter
@AllArgsConstructor
public enum LeftValueTypeEnum {

    CONSTANT("CONSTANT", "固定参数", "工作流固定参数，如提交人、主办方等，始终可用"),
    PARAMETER("PARAMETER", "业务参数", "业务单据参数，从业务快照中获取，需在参数定义表中配置");

    private final String code;
    private final String desc;
    private final String detail;

    public static LeftValueTypeEnum fromCode(String code) {
        for (LeftValueTypeEnum type : values()) {
            if (type.code.equals(code)) {
                return type;
            }
        }
        return CONSTANT;
    }
}
