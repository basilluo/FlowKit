package com.basil.flow.mq.dto;

import lombok.Data;

/**
 * @Author luole
 * description:
 */
@Data
public class OaEventDTO {
    /**
     * 审批流程code
     */
    private String workflowCode;
    /**
     * 流程实例code
     */
    private String workflowInstanceCode;
    /**
     * 事件类型
     */
    private String eventType;
    /**
     * 节点编码
     */
    private String nodeCode;
    /**
     * 事件参数
     */
    private String eventParam;
}
