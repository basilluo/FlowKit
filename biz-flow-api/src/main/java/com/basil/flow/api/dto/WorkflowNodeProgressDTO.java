package com.basil.flow.api.dto;

import java.io.Serializable;

/**
 * 节点进度 DTO — 展示审批流中每个节点的处理状态
 */
public class WorkflowNodeProgressDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 节点编码 */
    private String workflowNodeCode;

    /** 节点名称 */
    private String workflowNodeName;

    /** 节点类型（0:审批 1:抄送 2:逻辑 3:开始 4:结束） */
    private Integer nodeType;

    /** 节点序号 */
    private Integer serialNum;

    /** 节点状态（0:待处理 1:处理中 2:已通过 -1:已驳回 4:已失效） */
    private Integer nodeStatus;

    /** 状态描述 */
    private String nodeStatusDesc;

    /** 审批人姓名（多个用逗号分隔） */
    private String approvalUserNames;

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

    public Integer getNodeType() {
        return nodeType;
    }

    public void setNodeType(Integer nodeType) {
        this.nodeType = nodeType;
    }

    public Integer getSerialNum() {
        return serialNum;
    }

    public void setSerialNum(Integer serialNum) {
        this.serialNum = serialNum;
    }

    public Integer getNodeStatus() {
        return nodeStatus;
    }

    public void setNodeStatus(Integer nodeStatus) {
        this.nodeStatus = nodeStatus;
    }

    public String getNodeStatusDesc() {
        return nodeStatusDesc;
    }

    public void setNodeStatusDesc(String nodeStatusDesc) {
        this.nodeStatusDesc = nodeStatusDesc;
    }

    public String getApprovalUserNames() {
        return approvalUserNames;
    }

    public void setApprovalUserNames(String approvalUserNames) {
        this.approvalUserNames = approvalUserNames;
    }
}
