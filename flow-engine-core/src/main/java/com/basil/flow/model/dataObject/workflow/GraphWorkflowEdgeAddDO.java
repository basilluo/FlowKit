package com.basil.flow.model.dataObject.workflow;

import lombok.Data;

/**
 * 图引擎连线配置
 *
 * @author luole
 */
@Data
public class GraphWorkflowEdgeAddDO {

    /**
     * 前端连线ID
     */
    private String edgeId;

    /**
     * 源节点ID（前端ID）
     */
    private String sourceNodeId;

    /**
     * 目标节点ID（前端ID）
     */
    private String targetNodeId;

    /**
     * 源节点出口标识（条件分支节点使用：if, elif_1, else 等）
     */
    private String sourceHandle;
}
