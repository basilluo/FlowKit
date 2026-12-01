package com.basil.flow.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @Author luole
 * description:工作流节点接收类型枚举
 */
@AllArgsConstructor
@Getter
public enum WorkflowRecipientTypeEnum {

    /**
     * 人工审批
     */
    MANUAL(1, "人工审批"),

    /**
     * 自动通过
     */
    AUTO_PASS(2, "自动通过");

    /**
     * 接收类型码
     */
    private final Integer code;

    /**
     * 接收类型描述
     */
    private final String desc;

    /**
     * 根据接收类型码获取枚举
     *
     * @param code 接收类型码
     * @return 枚举值
     */
    public static WorkflowRecipientTypeEnum getByCode(Integer code) {
        if (code == null) {
            return null;
        }
        for (WorkflowRecipientTypeEnum type : values()) {
            if (type.getCode().equals(code)) {
                return type;
            }
        }
        return null;
    }
}
