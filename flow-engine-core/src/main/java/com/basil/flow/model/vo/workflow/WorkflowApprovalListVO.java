package com.basil.flow.model.vo.workflow;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.basil.flow.common.enums.BusinessTypeEnum;
import lombok.Data;

import java.util.Date;

/**
 * @Author luole
 * description:
 */
@Data
public class WorkflowApprovalListVO {
    /**
     * 流程实例code
     */
    private String workflowInstanceCode;
    /**
     * 工作流程code
     */
    private String workflowCode;
    /**
     * 工作流程名称
     */
    private String workflowName;
    /**
     * 工作流程状态 0：已提交； 1：处理中； 2：已通过；3：已挂起；4：已失效；5：待处理；-1已驳回；9：已结束
     */
    private Integer status;
    /**
     * 发起人
     */
    private String submitUserName;
    /**
     * 发起人编码
     */
    private String submitUserCode;
    /**
     * 发起时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;
    /**
     * 办结时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date dealTime;
    /**
     * 审批事项code
     */
    private String recipientCode;
    /**
     * 业务编码
     */
    private String businessCode;
    /**
     * 业务类型
     *
     * @see BusinessTypeEnum
     */
    private String businessType;
    /**
     * 流程类型      * create 创建 completed 完成 settlement 结算
     *
     */
    private String workflowType;
}
