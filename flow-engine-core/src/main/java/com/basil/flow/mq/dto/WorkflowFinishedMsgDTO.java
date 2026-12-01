package com.basil.flow.mq.dto;

import lombok.Data;

/**
 * @Author luole
 * description:
 */
@Data
public class WorkflowFinishedMsgDTO {
    /**
     * 流程实例编码
     */
    private String workflowInstanceCode;
    /**
     * 业务类型
     */
    private String businessType;
    /**
     * 业务编码
     */
    private String businessCode;
    /**
     * 审批结果
     */
    private Integer status;
}

