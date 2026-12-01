package com.basil.flow.service.workflow;

import com.baomidou.mybatisplus.extension.service.IService;
import com.basil.flow.model.po.EmsWorkflowTransitionPO;

import java.util.List;

/**
 * 流程流转连线表 服务类
 */
public interface EmsWorkflowTransitionService extends IService<EmsWorkflowTransitionPO> {

    List<EmsWorkflowTransitionPO> getByWorkflowCode(String workflowCode);

    List<EmsWorkflowTransitionPO> getByFromNodeCode(String workflowCode, String fromNodeCode);

    List<EmsWorkflowTransitionPO> getByToNodeCode(String workflowCode, String toNodeCode);
}
