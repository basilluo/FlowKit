package com.basil.flow.model;

import lombok.Data;

import java.util.List;

/**
 * @Author luole
 * description:审批流程快照
 */
@Data
public class WorkflowSnapshotDTO {
    /**
     * 审批流定义信息
     */
    private WorkflowDTO workflow;
    /**
     * 审批节点定义信息
     */
    private List<WorkflowNodeDTO> workflowNodeList;
    /**
     * 流转连线定义（图引擎使用）
     */
    private List<WorkflowTransitionDTO> transitionList;

}
