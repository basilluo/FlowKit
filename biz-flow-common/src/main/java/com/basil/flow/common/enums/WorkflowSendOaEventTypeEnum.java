package com.basil.flow.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @Author luole
 * description:工作流推送oa事件类型枚举
 */
@AllArgsConstructor
@Getter
public enum WorkflowSendOaEventTypeEnum {
    APPROVAL_TODO("approval_todo", "审批待办", 0),
    APPROVAL_DONE("approval_done", "审批已办", 2),
    WORKFLOW_FINISH("workflow_finish", "流程办结", 4),
    APPROVAL_NOTIFY("approval_notify", "审批抄送", 8);
    private final String code;
    private final String name;
    private final Integer value;

    public static WorkflowSendOaEventTypeEnum getByCode(String code) {
        for (WorkflowSendOaEventTypeEnum value : values()) {
            if (value.code.equals(code)) {
                return value;
            }
        }
        return null;
    }
}
