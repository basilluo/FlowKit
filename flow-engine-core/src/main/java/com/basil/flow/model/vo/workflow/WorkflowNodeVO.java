package com.basil.flow.model.vo.workflow;

import lombok.Data;

import java.util.List;

/**
 * 审批流程节点 VO（嵌套在 WorkflowTemplateDetailVO 中）
 *
 * @author luole
 */
@Data
public class WorkflowNodeVO {

    /**
     * 节点编码
     */
    private String workflowNodeCode;

    /**
     * 节点名称
     */
    private String workflowNodeName;

    /**
     * 节点序号
     */
    private Integer serialNum;

    /**
     * 审批方式 1=任一(或签) 2=所有(会签) 3=指定
     */
    private Integer approvalMethod;

    /**
     * 节点类型 0=审批 1=抄送 2=逻辑 3=开始 4=结束
     */
    private Integer nodeType;

    /**
     * 接收类型 1=人工审批 2=自动通过
     */
    private Integer recipientType;

    /**
     * 节点接收者规则列表
     */
    private List<WorkflowNodeRecipientVO> recipientList;

    /**
     * 节点条件组（每个节点只有一个条件组）
     */
    private WorkflowConditionGroupVO conditionGroup;

    /**
     * 画布布局信息（JSON字符串，图引擎使用）
     */
    private String layout;
}
