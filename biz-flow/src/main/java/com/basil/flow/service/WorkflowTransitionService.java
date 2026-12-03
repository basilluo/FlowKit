package com.basil.flow.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.basil.flow.model.po.WorkflowTransitionPO;

import java.util.List;

/**
 * 流程流转连线表 服务类
 */
public interface WorkflowTransitionService extends IService<WorkflowTransitionPO> {

    List<WorkflowTransitionPO> getByWorkflowCode(String workflowCode);

    List<WorkflowTransitionPO> getByFromNodeCode(String workflowCode, String fromNodeCode);

    List<WorkflowTransitionPO> getByToNodeCode(String workflowCode, String toNodeCode);
}
