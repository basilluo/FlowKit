package com.basil.flow.api.dto;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * 工作流实例 DTO — SDK 对外返回
 */
public class WorkflowInstanceDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 审批实例编码 */
    private String workflowInstanceCode;

    /** 流程编码 */
    private String workflowCode;

    /** 流程名称 */
    private String workflowName;

    /** 协会编码 */
    private String associationCode;

    /** 提交人账户编码 */
    private String submitUserCode;

    /** 提交人姓名 */
    private String submitUserName;

    /** 业务单据编码 */
    private String businessCode;

    /** 业务类型 */
    private String businessType;

    /** 审批状态（0:已提交 1:审批中 2:通过 -1:驳回 9:已结束） */
    private Integer status;

    /** 状态描述 */
    private String statusDesc;

    /** 流程开始时间 */
    private Date beginTime;

    /** 流程结束时间 */
    private Date endTime;

    /** 业务单据快照 */
    private String businessSnapshot;

    /** 实例描述（驳回原因等） */
    private String description;

    /** 节点进度列表 */
    private List<WorkflowNodeProgressDTO> nodeProgressList;

    public String getWorkflowInstanceCode() {
        return workflowInstanceCode;
    }

    public void setWorkflowInstanceCode(String workflowInstanceCode) {
        this.workflowInstanceCode = workflowInstanceCode;
    }

    public String getWorkflowCode() {
        return workflowCode;
    }

    public void setWorkflowCode(String workflowCode) {
        this.workflowCode = workflowCode;
    }

    public String getWorkflowName() {
        return workflowName;
    }

    public void setWorkflowName(String workflowName) {
        this.workflowName = workflowName;
    }

    public String getAssociationCode() {
        return associationCode;
    }

    public void setAssociationCode(String associationCode) {
        this.associationCode = associationCode;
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

    public Date getBeginTime() {
        return beginTime;
    }

    public void setBeginTime(Date beginTime) {
        this.beginTime = beginTime;
    }

    public Date getEndTime() {
        return endTime;
    }

    public void setEndTime(Date endTime) {
        this.endTime = endTime;
    }

    public String getBusinessSnapshot() {
        return businessSnapshot;
    }

    public void setBusinessSnapshot(String businessSnapshot) {
        this.businessSnapshot = businessSnapshot;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public List<WorkflowNodeProgressDTO> getNodeProgressList() {
        return nodeProgressList;
    }

    public void setNodeProgressList(List<WorkflowNodeProgressDTO> nodeProgressList) {
        this.nodeProgressList = nodeProgressList;
    }
}
