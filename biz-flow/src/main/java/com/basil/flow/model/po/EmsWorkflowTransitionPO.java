package com.basil.flow.model.po;

import com.baomidou.mybatisplus.annotation.TableName;
import com.basil.flow.common.base.model.BasePO;
import lombok.Data;

import java.io.Serializable;

/**
 * 流程流转连线表
 */
@TableName("t_ems_workflow_transition")
@Data
public class EmsWorkflowTransitionPO extends BasePO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 所属流程编码
     */
    private String workflowCode;

//    /**
//     * 连线编码
//     */
//    private String transitionCode;

    /**
     * 连线名称（如"通过分支""金额>1000"）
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
     * 优先级（多个 outgoing 边时，按优先级判断）
     */
    private Integer priority;
}