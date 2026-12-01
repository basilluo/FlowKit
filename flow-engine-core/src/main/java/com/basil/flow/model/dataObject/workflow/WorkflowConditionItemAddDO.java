package com.basil.flow.model.dataObject.workflow;

import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * 条件项新增请求体
 */
@Data
public class WorkflowConditionItemAddDO {

    /**
     * 左值类型：CONSTANT-固定参数, PARAMETER-业务参数
     */
    @NotBlank(message = "左值类型不能为空")
    private String leftValueType;

    /**
     * 固定参数编码（leftValueType=CONSTANT时使用）
     */
    private String leftConstantCode;

    /**
     * 业务参数编码（leftValueType=PARAMETER时使用）
     */
    private String leftParameterCode;

    /**
     * 操作符编码
     */
    @NotBlank(message = "操作符不能为空")
    private String operatorCode;

    /**
     * 右值类型：String/Number/Array
     */
    private String rightValueType;

    /**
     * 右值（字面量值，JSON格式）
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
