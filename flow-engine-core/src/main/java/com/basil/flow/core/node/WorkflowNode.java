package com.basil.flow.core.node;

import com.basil.flow.model.WorkflowNodeDTO;
import com.basil.flow.model.po.WorkflowInstancePO;

/**
 * @Author luole
 * description:
 */
public interface WorkflowNode {
    /**
     * 执行前处理逻辑
     *
     * @param node
     * @param instancePO 工作流实例
     */
    void beforeExecute(WorkflowInstancePO instancePO, WorkflowNodeDTO node);

    /**
     * 执行
     *
     * @param node
     * @param instancePO 工作流实例
     */
    void execute(WorkflowInstancePO instancePO, WorkflowNodeDTO node);

    /**
     * 执行后处理逻辑
     * * @param node
     * * @param instancePO 工作流实例
     */
    void afterExecute(WorkflowInstancePO instancePO, WorkflowNodeDTO node);


    /**
     * 获取下一个节点
     *
     * @param instancePO
     * @param workflowNodeCode
     * @return
     */
    WorkflowNodeDTO getNextNode(WorkflowInstancePO instancePO, String workflowNodeCode);
}
