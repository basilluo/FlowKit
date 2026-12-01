package com.basil.flow.model.po;
import com.baomidou.mybatisplus.annotation.TableName;
import com.basil.flow.common.base.model.BasePO;
import lombok.Data;

import java.io.Serializable;
/**
 * <p>
 * 工作流条件项表
 * </p>
 *
 * @author 
 * @since 2026-11-18
 */
@Data
@TableName("t_workflow_condition_item")
public class WorkflowConditionItemPO extends BasePO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 所属条件组编码
     */
    private String groupCode;

    /**
     * 左值类型：CONSTANT-常量字段, PARAMETER-工作流参数
     */
    private String leftValueType;

    /**
     * 常量字段编码（left_value_type=CONSTANT时使用，对应Java枚举）
     */
    private String leftConstantCode;

    /**
     * 工作流参数编码（left_value_type=PARAMETER时使用）
     */
    private String leftParameterCode;

    /**
     * 操作符编码（对应Java枚举OperatorEnum）
     */
    private String operatorCode;

    /**
     * 右值类型：String 字符，Number 数字 Array 数组
     */
    private String rightValueType;

    /**
     * 字面量值（right_value_type=LITERAL时使用，JSON存储支持多类型）
     */
    private String rightLiteralValue;

    /**
     * 条件描述（便于阅读）
     */
    private String description;

    /**
     * 排序号（同组内条件项的顺序）
     */
    private Integer sortOrder;

    /**
     * 是否启用：1-启用, 0-禁用
     */
    private Boolean enabled;
}
