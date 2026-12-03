package com.basil.flow.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.basil.flow.model.po.WorkflowNodePO;

import java.util.List;

/**
 * <p>
 * 审批流程节点定义表 服务类
 * </p>
 *
 * @author
 * @since 2026-04-27
 */
public interface WorkflowNodeService extends IService<WorkflowNodePO> {

    List<WorkflowNodePO> getByWorkflowCode(String workflowCode);

    WorkflowNodePO getByWorkflowNodeCode(String workflowNodeCode);

    WorkflowNodePO getNextNode(String workflowCode, Integer serialNum);

    /**
     * 根据流程编码软删除所有节点
     */
    void softDeleteByWorkflowCode(String workflowCode);

    /**
     * 根据节点编码软删除单个节点
     */
    void softDeleteByWorkflowNodeCode(String workflowNodeCode);
}
