package com.basil.flow.api.dto;

import java.io.Serializable;
import java.util.Date;

/**
 * 工作流任务（审批事项）DTO — SDK 对外返回
 */
public class WorkflowTaskDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 审批处理编码 */
    private String recipientCode;

    /** 审批实例编码 */
    private String workflowInstanceCode;

    /** 流程节点编码 */
    private String workflowNodeCode;

    /** 流程节点名称 */
    private String workflowNodeName;

    /** 审批人账户编码 */
    private String approvalUserCode;

    /** 审批人姓名 */
    private String approvalUserName;

    /** 审批状态（0:已提交 1:审批中 2:通过 -1:驳回 4:已失效） */
    private Integer status;

    /** 状态描述 */
    private String statusDesc;

    /** 业务到达时间 */
    private Date arriveTime;

    /** 审批时间 */
    private Date approvalTime;

    /** 审批意见 */
    private String approvalOpinion;

    /** 审批方式（1:人工审批 2:自动通过） */
    private Integer approvalMethod;

    /** ======== 关联实例信息 ======== */

    /** 业务单据编码 */
    private String businessCode;

    /** 业务类型 */
    private String businessType;

    /** 提交人账户编码 */
    private String submitUserCode;

    /** 提交人姓名 */
    private String submitUserName;

    /** 业务单据快照 */
    private String businessSnapshot;

    public String getRecipientCode() {
        return recipientCode;
    }

    public void setRecipientCode(String recipientCode) {
        this.recipientCode = recipientCode;
    }

    public String getWorkflowInstanceCode() {
        return workflowInstanceCode;
    }

    public void setWorkflowInstanceCode(String workflowInstanceCode) {
        this.workflowInstanceCode = workflowInstanceCode;
    }

    public String getWorkflowNodeCode() {
        return workflowNodeCode;
    }

    public void setWorkflowNodeCode(String workflowNodeCode) {
        this.workflowNodeCode = workflowNodeCode;
    }

    public String getWorkflowNodeName() {
        return workflowNodeName;
    }

    public void setWorkflowNodeName(String workflowNodeName) {
        this.workflowNodeName = workflowNodeName;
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

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public String getStatusDesc() {
        return statusDesc;
    }

    public void setStatusDesc(String statusDesc) {
        this.statusDesc = statusDesc;
    }

    public Date getArriveTime() {
        return arriveTime;
    }

    public void setArriveTime(Date arriveTime) {
        this.arriveTime = arriveTime;
    }

    public Date getApprovalTime() {
        return approvalTime;
    }

    public void setApprovalTime(Date approvalTime) {
        this.approvalTime = approvalTime;
    }

    public String getApprovalOpinion() {
        return approvalOpinion;
    }

    public void setApprovalOpinion(String approvalOpinion) {
        this.approvalOpinion = approvalOpinion;
    }

    public Integer getApprovalMethod() {
        return approvalMethod;
    }

    public void setApprovalMethod(Integer approvalMethod) {
        this.approvalMethod = approvalMethod;
    }

    public String getBusinessCode() {
        return businessCode;
    }

    public void setBusinessCode(String businessCode) {
        this.businessCode = businessCode;
    }

    public String getBusinessType() {
        return businessType;
    }

    public void setBusinessType(String businessType) {
        this.businessType = businessType;
    }

    public String getSubmitUserCode() {
        return submitUserCode;
    }

    public void setSubmitUserCode(String submitUserCode) {
        this.submitUserCode = submitUserCode;
    }

    public String getSubmitUserName() {
        return submitUserName;
    }

    public void setSubmitUserName(String submitUserName) {
        this.submitUserName = submitUserName;
    }

    public String getBusinessSnapshot() {
        return businessSnapshot;
    }

    public void setBusinessSnapshot(String businessSnapshot) {
        this.businessSnapshot = businessSnapshot;
    }
}
