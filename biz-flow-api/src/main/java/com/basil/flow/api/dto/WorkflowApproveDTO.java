package com.basil.flow.api.dto;

import java.io.Serializable;

/**
 * 审批/驳回 请求 DTO
 */
public class WorkflowApproveDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 审批实例编码 */
    private String workflowInstanceCode;

    /** 审批处理编码 */
    private String recipientCode;

    /** 审批人账户编码 */
    private String approvalUserCode;

    /** 审批人姓名 */
    private String approvalUserName;

    /** 审批意见 */
    private String remark;

    public String getWorkflowInstanceCode() {
        return workflowInstanceCode;
    }

    public void setWorkflowInstanceCode(String workflowInstanceCode) {
        this.workflowInstanceCode = workflowInstanceCode;
    }

    public String getRecipientCode() {
        return recipientCode;
    }

    public void setRecipientCode(String recipientCode) {
        this.recipientCode = recipientCode;
    }

    public String getApprovalUserCode() {
        return approvalUserCode;
    }

    public void setApprovalUserCode(String approvalUserCode) {
        this.approvalUserCode = approvalUserCode;
    }

    public String getApprovalUserName() {
        return approvalUserName;
    }

    public void setApprovalUserName(String approvalUserName) {
        this.approvalUserName = approvalUserName;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }
}
