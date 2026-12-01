package com.basil.flow.service.workflow;

import com.baomidou.mybatisplus.extension.service.IService;
import com.basil.flow.model.po.EmsWorkflowNodePO;

import java.util.List;

/**
 * <p>
 * 审批流程节点定义表 服务类
 * </p>
 *
 * @author
 * @since 2026-04-27
 */
public interface EmsWorkflowNodeService extends IService<EmsWorkflowNodePO> {

    List<EmsWorkflowNodePO> getByWorkflowCode(String workflowCode);

    EmsWorkflowNodePO getByWorkflowNodeCode(String workflowNodeCode);

    EmsWorkflowNodePO getNextNode(String workflowCode, Integer serialNum);

    /**
     * 根据流程编码软删除所有节点
     */
    void softDeleteByWorkflowCode(String workflowCode);

    /**
     * 根据节点编码软删除单个节点
     */
    void softDeleteByWorkflowNodeCode(String workflowNodeCode);
}
