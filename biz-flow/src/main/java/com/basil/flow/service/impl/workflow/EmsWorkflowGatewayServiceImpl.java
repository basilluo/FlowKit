package com.basil.flow.service.impl.workflow;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.basil.flow.mapper.workflow.EmsWorkflowGatewayMapper;
import com.basil.flow.model.po.EmsWorkflowGatewayPO;
import com.basil.flow.service.workflow.EmsWorkflowGatewayService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 流程网关定义表 服务实现类
 */
@Service
public class EmsWorkflowGatewayServiceImpl extends ServiceImpl<EmsWorkflowGatewayMapper, EmsWorkflowGatewayPO> implements EmsWorkflowGatewayService {

    @Override
    public List<EmsWorkflowGatewayPO> getByWorkflowCode(String workflowCode) {
        QueryWrapper<EmsWorkflowGatewayPO> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda()
                .eq(EmsWorkflowGatewayPO::getWorkflowCode, workflowCode)
                .eq(EmsWorkflowGatewayPO::getIsDeleted, false);
        return list(queryWrapper);
    }

    @Override
    public EmsWorkflowGatewayPO getByGatewayCode(String workflowCode, String gatewayCode) {
        QueryWrapper<EmsWorkflowGatewayPO> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda()
                .eq(EmsWorkflowGatewayPO::getWorkflowCode, workflowCode)
                .eq(EmsWorkflowGatewayPO::getGatewayCode, gatewayCode)
                .eq(EmsWorkflowGatewayPO::getIsDeleted, false);
        return getOne(queryWrapper);
    }
}
