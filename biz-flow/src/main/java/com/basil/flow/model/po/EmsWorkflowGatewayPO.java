package com.basil.flow.model.po;

import com.baomidou.mybatisplus.annotation.TableName;
import com.basil.flow.common.base.model.BasePO;
import lombok.Data;

import java.io.Serializable;

/**
 * 流程网关定义表
 */
@TableName("t_ems_workflow_gateway")
@Data
@Deprecated
public class EmsWorkflowGatewayPO extends BasePO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 所属流程编码
     */
    private String workflowCode;

    /**
     * 网关编码（与 workflow_node_code 一一对应）
     */
    private String gatewayCode;

    /**
     * 网关类型: 1-排他网关(XOR) 2-并行网关(AND) 3-包容网关(OR) 4-汇聚网关
     */
    private Integer gatewayType;

    /**
     * 默认跳转目标节点编码（排他/包容网关当所有条件不满足时）
     */
    private String defaultTarget;
}