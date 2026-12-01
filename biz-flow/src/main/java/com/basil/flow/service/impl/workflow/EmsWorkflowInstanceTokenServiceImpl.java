package com.basil.flow.service.impl.workflow;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.basil.flow.mapper.workflow.EmsWorkflowInstanceTokenMapper;
import com.basil.flow.model.po.EmsWorkflowInstanceTokenPO;
import com.basil.flow.service.workflow.EmsWorkflowInstanceTokenService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 流程运行时令牌表 服务实现类
 */
@Service
public class EmsWorkflowInstanceTokenServiceImpl extends ServiceImpl<EmsWorkflowInstanceTokenMapper, EmsWorkflowInstanceTokenPO> implements EmsWorkflowInstanceTokenService {

    @Override
    public List<EmsWorkflowInstanceTokenPO> getByInstanceCode(String workflowInstanceCode) {
        QueryWrapper<EmsWorkflowInstanceTokenPO> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda()
                .eq(EmsWorkflowInstanceTokenPO::getWorkflowInstanceCode, workflowInstanceCode)
                .eq(EmsWorkflowInstanceTokenPO::getIsDeleted, false);
        return list(queryWrapper);
    }

    @Override
    public List<EmsWorkflowInstanceTokenPO> getActiveByInstanceCode(String workflowInstanceCode) {
        QueryWrapper<EmsWorkflowInstanceTokenPO> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda()
                .eq(EmsWorkflowInstanceTokenPO::getWorkflowInstanceCode, workflowInstanceCode)
                .eq(EmsWorkflowInstanceTokenPO::getTokenStatus, 0)
                .eq(EmsWorkflowInstanceTokenPO::getIsDeleted, false);
        return list(queryWrapper);
    }

    @Override
    public List<EmsWorkflowInstanceTokenPO> getByNodeCode(String workflowInstanceCode, String nodeCode) {
        QueryWrapper<EmsWorkflowInstanceTokenPO> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda()
                .eq(EmsWorkflowInstanceTokenPO::getWorkflowInstanceCode, workflowInstanceCode)
                .eq(EmsWorkflowInstanceTokenPO::getNodeCode, nodeCode)
                .eq(EmsWorkflowInstanceTokenPO::getIsDeleted, false);
        return list(queryWrapper);
    }
}
