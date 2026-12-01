package com.basil.flow.common.enums;

/**
 * @program: xlian-mdm-manage
 * @description:
 * @author: jianyu
 * @created: 2024/11/14 14:22
 */
public enum WorkflowPushTaskStateEnum {
    WAIT_PUSH(0, "待推送"),
    PUSHING(1, "推送中"),
    PUSH_SUCCESS(2, "推送成功"),
    PUSH_FAIL(3, "推送失败"),
    ;

    private Integer code;

    private String desc;

    WorkflowPushTaskStateEnum(Integer code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public Integer getCode() {
        return code;
    }

    public String getDesc() {
        return desc;
    }
}
