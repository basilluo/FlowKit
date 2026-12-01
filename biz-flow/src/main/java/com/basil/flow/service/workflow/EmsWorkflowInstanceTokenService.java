package com.basil.flow.service.workflow;

import com.baomidou.mybatisplus.extension.service.IService;
import com.basil.flow.model.po.EmsWorkflowInstanceTokenPO;

import java.util.List;

/**
 * 流程运行时令牌表 服务类
 */
public interface EmsWorkflowInstanceTokenService extends IService<EmsWorkflowInstanceTokenPO> {

    List<EmsWorkflowInstanceTokenPO> getByInstanceCode(String workflowInstanceCode);

    List<EmsWorkflowInstanceTokenPO> getActiveByInstanceCode(String workflowInstanceCode);

    List<EmsWorkflowInstanceTokenPO> getByNodeCode(String workflowInstanceCode, String nodeCode);
}
