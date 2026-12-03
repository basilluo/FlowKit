package com.basil.flow.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.basil.flow.mapper.WorkflowNodeMapper;
import com.basil.flow.model.po.WorkflowNodePO;
import com.basil.flow.service.WorkflowNodeService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * <p>
 * 审批流程节点定义表 服务实现类
 * </p>
 *
 * @author
 * @since 2026-04-27
 */
@Service
public class WorkflowNodeServiceImpl extends ServiceImpl<WorkflowNodeMapper, WorkflowNodePO> implements WorkflowNodeService {

    @Override
    public List<WorkflowNodePO> getByWorkflowCode(String workflowCode) {
        QueryWrapper<WorkflowNodePO> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(WorkflowNodePO::getWorkflowCode, workflowCode)
                .eq(WorkflowNodePO::getIsDeleted, false);
        return list(queryWrapper);
    }

    @Override
    public WorkflowNodePO getByWorkflowNodeCode(String workflowNodeCode) {
        QueryWrapper<WorkflowNodePO> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(WorkflowNodePO::getWorkflowNodeCode, workflowNodeCode)
                .eq(WorkflowNodePO::getIsDeleted, false);
        return getOne(queryWrapper);
    }

    @Override
    public WorkflowNodePO getNextNode(String workflowCode, Integer serialNum) {
        QueryWrapper<WorkflowNodePO> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(WorkflowNodePO::getWorkflowCode, workflowCode)
                .gt(WorkflowNodePO::getSerialNum, serialNum)
                .eq(WorkflowNodePO::getIsDeleted, false)
                .orderByAsc(WorkflowNodePO::getSerialNum);
        return getOne(queryWrapper);
    }

    @Override
    public void softDeleteByWorkflowCode(String workflowCode) {
        UpdateWrapper<WorkflowNodePO> updateWrapper = new UpdateWrapper<>();
        updateWrapper.lambda().set(WorkflowNodePO::getIsDeleted, true)
                .eq(WorkflowNodePO::getWorkflowCode, workflowCode)
                .eq(WorkflowNodePO::getIsDeleted, false);
        baseMapper.update(null, updateWrapper);
    }

    @Override
    public void softDeleteByWorkflowNodeCode(String workflowNodeCode) {
        UpdateWrapper<WorkflowNodePO> updateWrapper = new UpdateWrapper<>();
        updateWrapper.lambda().set(WorkflowNodePO::getIsDeleted, true)
                .eq(WorkflowNodePO::getWorkflowNodeCode, workflowNodeCode)
                .eq(WorkflowNodePO::getIsDeleted, false);
        baseMapper.update(null, updateWrapper);
    }
}
