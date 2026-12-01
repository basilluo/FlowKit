package com.basil.flow.service.impl.workflow;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.basil.flow.mapper.workflow.EmsWorkflowTransitionMapper;
import com.basil.flow.model.po.EmsWorkflowTransitionPO;
import com.basil.flow.service.workflow.EmsWorkflowTransitionService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 流程流转连线表 服务实现类
 */
@Service
public class EmsWorkflowTransitionServiceImpl extends ServiceImpl<EmsWorkflowTransitionMapper, EmsWorkflowTransitionPO> implements EmsWorkflowTransitionService {

    @Override
    public List<EmsWorkflowTransitionPO> getByWorkflowCode(String workflowCode) {
        QueryWrapper<EmsWorkflowTransitionPO> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda()
                .eq(EmsWorkflowTransitionPO::getWorkflowCode, workflowCode)
                .eq(EmsWorkflowTransitionPO::getIsDeleted, false);
        return list(queryWrapper);
    }

    @Override
    public List<EmsWorkflowTransitionPO> getByFromNodeCode(String workflowCode, String fromNodeCode) {
        QueryWrapper<EmsWorkflowTransitionPO> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda()
                .eq(EmsWorkflowTransitionPO::getWorkflowCode, workflowCode)
                .eq(EmsWorkflowTransitionPO::getFromNodeCode, fromNodeCode)
                .eq(EmsWorkflowTransitionPO::getIsDeleted, false)
                .orderByAsc(EmsWorkflowTransitionPO::getPriority);
        return list(queryWrapper);
    }

    @Override
    public List<EmsWorkflowTransitionPO> getByToNodeCode(String workflowCode, String toNodeCode) {
        QueryWrapper<EmsWorkflowTransitionPO> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda()
                .eq(EmsWorkflowTransitionPO::getWorkflowCode, workflowCode)
                .eq(EmsWorkflowTransitionPO::getToNodeCode, toNodeCode)
                .eq(EmsWorkflowTransitionPO::getIsDeleted, false);
        return list(queryWrapper);
    }
}
