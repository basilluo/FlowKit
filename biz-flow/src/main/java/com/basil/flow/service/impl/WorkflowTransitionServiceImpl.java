package com.basil.flow.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.basil.flow.mapper.WorkflowTransitionMapper;
import com.basil.flow.model.po.WorkflowTransitionPO;
import com.basil.flow.service.WorkflowTransitionService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 流程流转连线表 服务实现类
 */
@Service
public class WorkflowTransitionServiceImpl extends ServiceImpl<WorkflowTransitionMapper, WorkflowTransitionPO> implements WorkflowTransitionService {

    @Override
    public List<WorkflowTransitionPO> getByWorkflowCode(String workflowCode) {
        QueryWrapper<WorkflowTransitionPO> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda()
                .eq(WorkflowTransitionPO::getWorkflowCode, workflowCode)
                .eq(WorkflowTransitionPO::getIsDeleted, false);
        return list(queryWrapper);
    }

    @Override
    public List<WorkflowTransitionPO> getByFromNodeCode(String workflowCode, String fromNodeCode) {
        QueryWrapper<WorkflowTransitionPO> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda()
                .eq(WorkflowTransitionPO::getWorkflowCode, workflowCode)
                .eq(WorkflowTransitionPO::getFromNodeCode, fromNodeCode)
                .eq(WorkflowTransitionPO::getIsDeleted, false)
                .orderByAsc(WorkflowTransitionPO::getPriority);
        return list(queryWrapper);
    }

    @Override
    public List<WorkflowTransitionPO> getByToNodeCode(String workflowCode, String toNodeCode) {
        QueryWrapper<WorkflowTransitionPO> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda()
                .eq(WorkflowTransitionPO::getWorkflowCode, workflowCode)
                .eq(WorkflowTransitionPO::getToNodeCode, toNodeCode)
                .eq(WorkflowTransitionPO::getIsDeleted, false);
        return list(queryWrapper);
    }
}
