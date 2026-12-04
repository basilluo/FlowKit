package com.basil.flow.model.vo.workflow;

import lombok.Data;

import java.util.List;

/**
 * 图引擎节点 VO
 *
 * @author luole
 */
@Data
public class GraphWorkflowNodeVO {

    /**
     * 节点编码
     */
    private String workflowNodeCode;

    /**
     * 前端节点ID
     */
    private String nodeId;

    /**
     * 节点名称
     */
    private String workflowNodeName;

    /**
     * 节点类型 0=审批 1=抄送 2=条件分支逻辑 3=开始 4=结束
     */
    private Integer nodeType;

    /**
     * 审批方式 1=或签 2=会签
     */
    private Integer approvalMethod;

    /**
     * 接收类型 1=人工审批 2=自动通过
     */
    private Integer recipientType;

    /**
     * 节点接收者规则列表
     */
    private List<WorkflowNodeRecipientVO> recipientList;

    /**
     * 画布布局信息（JSON字符串）
     */
    private String layout;

    /**
     * 条件分支配置
     */
    private List<GraphWorkflowNodeBranchVO> branches;

    /**
     * 节点事件配置列表
     */
    private List<GraphWorkflowNodeEventVO> eventList;
}
