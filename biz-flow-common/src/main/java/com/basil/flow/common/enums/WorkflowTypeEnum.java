package com.basil.flow.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @Author luole
 * description:
 */
@AllArgsConstructor
@Getter
public enum WorkflowTypeEnum {
    //  流程类型(0:创建审批，1：完成审批 ，2：结算审批)'
    CREATE(0, "创建审批"),
    COMPLETE(1, "完成审批"),
    SETTLE(2, "结算审批");
    private final Integer code;
    private final String name;

}
