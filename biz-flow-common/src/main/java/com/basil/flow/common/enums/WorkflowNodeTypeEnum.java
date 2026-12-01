package com.basil.flow.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @Author luole
 * description:工作流节点类型枚举
 */
@AllArgsConstructor
@Getter
public enum WorkflowNodeTypeEnum {

    /**
     * 审批节点
     */
    APPROVAL(0, "审批节点"),

    /**
     * 抄送节点
     */
    NOTIFY(1, "抄送节点"),

    /**
     * 逻辑节点
     */
    LOGIC(2, "逻辑节点"),

    /**
     * 开始节点
     */
    START(3, "开始节点"),

    /**
     * 结束节点
     */
    END(4, "结束节点");

    /**
     * 节点类型码
     */
    private final Integer code;

    /**
     * 节点类型描述
     */
    private final String desc;

    /**
     * 根据节点类型码获取枚举
     *
     * @param code 节点类型码
     * @return 枚举值
     */
    public static WorkflowNodeTypeEnum getByCode(Integer code) {
        if (code == null) {
            return null;
        }
        for (WorkflowNodeTypeEnum type : values()) {
            if (type.getCode().equals(code)) {
                return type;
            }
        }
        return null;
    }
}
