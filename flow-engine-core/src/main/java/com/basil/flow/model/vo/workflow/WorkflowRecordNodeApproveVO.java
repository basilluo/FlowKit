package com.basil.flow.model.vo.workflow;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.util.Date;

/**
 * @Author luole
 * description:
 */
@Data
public class WorkflowRecordNodeApproveVO {
    /**
     * 节点审批人编码
     */
    private String workflowNodeApprovalUserCode;
    /**
     * 节点审批人姓名
     */
    private String workflowNodeApprovalUserName;
    /**
     * 审批状态  1：处理中； 2：已通过；3：已挂起；4：已失效；5：待处理；-1已驳回；
     */
    private Integer status;
    /**
     * 审批方式 1：人工审批 2：自动通过
     *
     */
    private Integer approvalMethod;
    /**
     * 审批到达时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date arriveTime;
    /**
     * 节点审批时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date workflowNodeApprovalTime;
    /**
     * 处理意见
     */
    private String workflowNodeApprovalRemark;
}
