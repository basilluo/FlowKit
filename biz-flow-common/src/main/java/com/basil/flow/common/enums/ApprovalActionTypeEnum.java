package com.basil.flow.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @Author luole
 * description:审批动作类型
 */
@AllArgsConstructor
@Getter
public enum ApprovalActionTypeEnum {
    SUBMIT("SUBMIT", "提交", 0),
    APPROVE("APPROVE", "通过", 1),
    REJECT("REJECT", "驳回", 2),
    TRANSFER("TRANSFER", "转交", 3),
    ADD("ADD", "加签", 4),
    COMMISSION("NOTIFY", "抄送", 5),
    END("END", "结束", 9),
    ;
    private String code;
    private String name;
    private Integer value;

    public static ApprovalActionTypeEnum getByCode(String code) {
        for (ApprovalActionTypeEnum item : ApprovalActionTypeEnum.values()) {
            if (item.code.equals(code)) {
                return item;
            }
        }
        return null;
    }
}
