package com.basil.flow.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @Author luole
 * description:审批规则类型枚举
 */
@AllArgsConstructor
@Getter
@Deprecated
public enum ApprovalRuleTypeEnum {
    DIRECT_SUPERVISOR("直属上级", "direct_supervisor", "directSupervisor"),
    DIRECT_UP_UP_SUPERVISOR("直属上上级", "direct_up_supervisor", "directUpSupervisor"),
    DESIGNATED_EMPLOYEE("指定员工", "designated_employee", "designatedEmployee"),
    DESIGNATED_POSITION("指定岗位", "designated_position", "designatedPosition"),
    SUBMITTER("提交人", "submitter", "submitter"),
    ;
    private String desc;
    private String code;
    private String className;

    public static ApprovalRuleTypeEnum getByCode(String code) {
        for (ApprovalRuleTypeEnum type : values()) {
            if (type.getCode().equals(code)) {
                return type;
            }
        }
        return null;
    }
}
