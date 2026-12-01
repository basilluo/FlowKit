package com.basil.flow.model.dataObject.workflow;

import lombok.Data;

/**
 * @Author luole
 * description:
 */
@Data
public class WorkflowApprovalActionDO {
    /**
     * 流程实例code
     */
    private String workflowInstanceCode;
    /**
     * 流程处理编码
     */
    private String recipientCode;
    /**
     * 审批动作-APPROVE:通过 REJECT:驳回
     */
    private String approvalAction;
    /**
     * 处理意见
     */
    private String approvalOpinion;
    /**
     * 处理人
     */
    private String accountCode;
}
