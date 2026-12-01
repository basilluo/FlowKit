package com.basil.flow.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 常量字段枚举 - 条件左值可选的固定参数
 */
@Getter
@AllArgsConstructor
public enum ConstantFieldEnum {

    SUBMITTER("SUBMITTER", "提交人", FieldType.STRING),
    SUBMITTER_DEPT("SUBMITTER_DEPT", "提交人部门", FieldType.STRING),
    SUBMITTER_POSITION("SUBMITTER_POSITION", "提交人岗位", FieldType.STRING),
    CURRENT_USER("CURRENT_USER", "当前用户", FieldType.STRING),
    CURRENT_TIME("CURRENT_TIME", "当前时间", FieldType.DATE),
    BUSINESS_TYPE("BUSINESS_TYPE", "业务类型", FieldType.STRING),
    BUSINESS_CODE("BUSINESS_CODE", "业务编码", FieldType.STRING),
    WORKFLOW_CODE("WORKFLOW_CODE", "流程编码", FieldType.STRING);

    private final String code;
    private final String name;
    private final FieldType fieldType;

    public static ConstantFieldEnum fromCode(String code) {
        for (ConstantFieldEnum field : values()) {
            if (field.code.equals(code)) {
                return field;
            }
        }
        return null;
    }
}
