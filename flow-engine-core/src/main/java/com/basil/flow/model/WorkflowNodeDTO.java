package com.basil.flow.model;

import lombok.Data;

import java.util.List;

/**
 * @Author luole
 * description:
 */
@Data
public class WorkflowNodeDTO {

    /**
     * 流程编码
     */
    private String workflowCode;

    /**
     * 流程节点编码
     */
    private String workflowNodeCode;

    /**
     * 流程节点名称
     */
    private String workflowNodeName;

    /**
     * 节点序号
     */
    private Integer serialNum;

    /**
     * 审批方式(1:任意一人 2:所有人员 3:指定人员)
     */
    private Integer approvalMethod;

    /**
     * 节点类型：0：审批节点 1：抄送节点 2:逻辑节点 3：开始节点 4：结束节点
     */
    private Integer nodeType;

    /**
     * 节点接收类型 1:人工审批 2:自动通过
     */
    private Integer recipientType;
    /**
     * 审批节点接受者定义信息
     */
    private List<WorkflowNodeRecipientDTO> nodeRecipientList;
}
