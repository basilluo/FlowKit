package com.basil.flow.model.vo.workflow;

import lombok.Data;
import lombok.experimental.Accessors;

/**
 * 条件左值下拉选项VO
 */
@Data
@Accessors(chain = true)
public class ConditionLeftValueOptionVO {

    /**
     * 参数编码
     */
    private String code;

    /**
     * 参数名称（显示文本）
     */
    private String name;

    /**
     * 参数类型：FIXED-固定参数, BUSINESS-业务参数
     */
    private String type;

    /**
     * 字段类型：STRING/NUMBER/DATE/BOOLEAN/ENUM
     */
    private String fieldType;

    /**
     * 类型描述（用于分组显示）
     */
    private String typeLabel;
}
