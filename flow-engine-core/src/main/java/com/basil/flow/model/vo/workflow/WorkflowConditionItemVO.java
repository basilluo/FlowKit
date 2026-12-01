package com.basil.flow.model.vo.workflow;

import lombok.Data;
import lombok.experimental.Accessors;

/**
 * 条件项VO
 */
@Data
@Accessors(chain = true)
public class WorkflowConditionItemVO {

    /**
     * 条件项编码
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
     * 固定参数名称（用于显示）
     */
    private String leftConstantName;

    /**
     * 业务参数编码
     */
    private String leftParameterCode;

    /**
     * 业务参数名称（用于显示）
     */
    private String leftParameterName;

    /**
     * 操作符编码
     */
    private String operatorCode;

    /**
     * 操作符名称（用于显示）
     */
    private String operatorName;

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
