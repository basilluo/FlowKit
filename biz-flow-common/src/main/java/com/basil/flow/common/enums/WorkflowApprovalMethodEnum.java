package com.basil.flow.common.enums;


import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @Author luole
 * description:工作流审批方式枚举
 */
@AllArgsConstructor
@Getter
public enum WorkflowApprovalMethodEnum {

    /**
     * 任意一人审批
     */
    ANY_ONE(1, "任意一人"),

    /**
     * 所有人员审批
     */
    ALL(2, "所有人员"),

    /**
     * 指定人员审批
     */
    SPECIFIED(3, "指定人员");

    /**
     * 审批方式码
     */
    private final Integer code;

    /**
     * 审批方式描述
     */
    private final String desc;

    /**
     * 根据审批方式码获取枚举
     *
     * @param code 审批方式码
     * @return 枚举值
     */
    public static WorkflowApprovalMethodEnum getByCode(Integer code) {
        if (code == null) {
            return null;
        }
        for (WorkflowApprovalMethodEnum method : values()) {
            if (method.getCode().equals(code)) {
                return method;
            }
        }
        return null;
    }
}
