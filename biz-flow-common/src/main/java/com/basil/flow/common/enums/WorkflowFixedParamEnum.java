package com.basil.flow.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 工作流固定参数枚举
 * 用于条件左值选择，这些参数在流程运行时始终可用
 */
@Getter
@AllArgsConstructor
public enum WorkflowFixedParamEnum {

    SUBMITTER_CODE("SUBMITTER_CODE", "提交人编码", FieldType.STRING),
    SUBMITTER_DEPT_CODE("SUBMITTER_DEPT_CODE", "提交人部门编码", FieldType.STRING),
    BIZ_ORGANIZATION_CODE("BIZ_ORGANIZATION_CODE", "业务所属机构编码", FieldType.STRING),
    BUSINESS_TYPE_CODE("BUSINESS_TYPE_CODE", "业务类型编码", FieldType.STRING);

    private final String code;
    private final String name;
    private final FieldType fieldType;

    public static WorkflowFixedParamEnum fromCode(String code) {
        for (WorkflowFixedParamEnum param : values()) {
            if (param.code.equals(code)) {
                return param;
            }
        }
        return null;
    }
}
