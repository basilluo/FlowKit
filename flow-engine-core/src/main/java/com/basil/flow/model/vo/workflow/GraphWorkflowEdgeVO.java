package com.basil.flow.model.vo.workflow;

import lombok.Data;

/**
 * 图引擎连线 VO
 *
 * @author luole
 */
@Data
public class GraphWorkflowEdgeVO {

    /**
     * 前端连线ID
     */
    private String edgeId;

    /**
     * 源节点编码
     */
    private String sourceNodeCode;

    /**
     * 目标节点编码
     */
    private String targetNodeCode;

    /**
     * 源节点出口标识
     */
    private String sourceHandle;
}
