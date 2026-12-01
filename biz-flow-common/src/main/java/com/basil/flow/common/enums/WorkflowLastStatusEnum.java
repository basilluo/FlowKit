package com.basil.flow.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @Author luole
 * description:
 */
@AllArgsConstructor
@Getter
public enum WorkflowLastStatusEnum {

    SUBMIT("submit", "submitItems", "已提交-仅提交人"),
    CC("cc", "ccToMeItems", "抄送"),
    DONE("done", "completedItem", "已办"),
    WAIT_DONE("waitDone", "waitDealItem", "待办"),
    SUBMITTER_DONE("submitterDone", "completedItem", "提交人已办"),

    SUBMITTER_WAIT_DONE("submitterWaitDone", "submitItems", "提交人待办"),
    ;


    /**
     * Code
     */
    private String Code;

    /**
     * 对应的列表
     */
    private String pageType;


    /**
     * 描述
     */
    private String desc;


    public static WorkflowLastStatusEnum getByCode(String code) {
        for (WorkflowLastStatusEnum value : WorkflowLastStatusEnum.values()) {
            if (value.getCode().equals(code)) {
                return value;
            }
        }
        return CC;
    }
}
