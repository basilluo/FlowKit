package com.basil.flow.model.dataObject.workflow;

import lombok.Data;

/**
 * 条件项编辑请求体
 */
@Data
public class WorkflowConditionItemEditDO {

    /**
     * 条件项编码（编辑时使用）
     */
    private Long itemCode;

    /**
     * 左值类型
     */
    private String leftValueType;

    /**
     * 固定参数编码
     */
    private String leftConstantCode;

    /**
     * 业务参数编码
     */
    private String leftParameterCode;

    /**
     * 操作符编码
     */
    private String operatorCode;

    /**
     * 右值类型
     */
    private String rightValueType;

    /**
     * 右值
     */
    private String rightLiteralValue;

    /**
     * 条件描述
     */
    private String description;

    /**
     * 排序号
     */
    private Integer sortOrder;
}
