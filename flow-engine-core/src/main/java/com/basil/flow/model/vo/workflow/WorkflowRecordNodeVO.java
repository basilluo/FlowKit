package com.basil.flow.model.vo.workflow;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.util.Date;
import java.util.List;

/**
 * @Author luole
 * description:
 */
@Data
public class WorkflowRecordNodeVO {
    /**
     * 流程实例code
     */
    private String workflowInstanceCode;
    /**
     * 节点code
     */
    private String workflowNodeCode;
    /**
     * 节点类型 0：审批节点 1：抄送节点 3：开始节点 4：结束节点
     */
    private Integer workflowNodeType;
    /**
     * 节点审批方式 1：或签（任意一人审批）； 2：会签（全部人员审批）
     */
    private Integer approvalMethod;
    /**
     * 节点名称
     */
    private String workflowNodeName;
    /**
     * 节点状态 1：处理中； 2：已通过；-1已驳回；
     */
    private Integer workflowNodeStatus;
    /**
     * 节点到达时间
     *
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date nodeArriveTime;
    /**
     * 节点处理时间
     *
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date nodeDealTime;
    /**
     * 业务类型
     * meeting_create:会议创建，meeting_completed:会议完成，meeting_settlement:会议结算，outer_create:院外创建，outer_completed:院外完成，outer_settlement:结算结算
     */
    private String businessType;
    /**
     * 节点审批人
     */
    private List<WorkflowRecordNodeApproveVO> nodeApproveVOList;

}