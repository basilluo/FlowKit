package com.basil.flow.service.workflow;

import com.baomidou.mybatisplus.extension.service.IService;
import com.basil.flow.model.po.EmsWorkflowGatewayPO;

import java.util.List;

/**
 * 流程网关定义表 服务类
 */
public interface EmsWorkflowGatewayService extends IService<EmsWorkflowGatewayPO> {

    List<EmsWorkflowGatewayPO> getByWorkflowCode(String workflowCode);

    EmsWorkflowGatewayPO getByGatewayCode(String workflowCode, String gatewayCode);
}
