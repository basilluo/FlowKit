package com.basil.flow.model;

import lombok.Data;

/**
 * 网关定义 DTO — 用于流程快照
 */
@Data
public class WorkflowGatewayDTO {

    /**
     * 网关编码（与 workflowNodeCode 一一对应）
     */
    private String gatewayCode;

    /**
     * 网关类型: 1-排他网关(XOR) 2-并行网关(AND) 3-包容网关(OR) 4-汇聚网关
     */
    private Integer gatewayType;

    /**
     * 默认跳转目标节点编码
     */
    private String defaultTarget;
}
