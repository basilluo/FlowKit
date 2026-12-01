package com.basil.flow.model;

import lombok.Data;

/**
 * 流程流转连线 DTO — 用于流程快照
 */
@Data
public class WorkflowTransitionDTO {

    /**
     * 连线编码
     */
    private String transitionCode;

    /**
     * 连线名称
     */
    private String transitionName;

    /**
     * 源节点编码
     */
    private String fromNodeCode;

    /**
     * 目标节点编码
     */
    private String toNodeCode;

    /**
     * 条件表达式
     */
    private String conditionExpr;

    /**
     * 条件描述
     */
    private String conditionDesc;

    /**
     * 优先级
     */
    private Integer priority;
}
