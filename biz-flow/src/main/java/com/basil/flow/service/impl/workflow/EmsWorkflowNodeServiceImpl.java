package com.basil.flow.service.impl.workflow;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.basil.flow.mapper.workflow.EmsWorkflowNodeMapper;
import com.basil.flow.model.po.EmsWorkflowNodePO;
import com.basil.flow.service.workflow.EmsWorkflowNodeService;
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
public class EmsWorkflowNodeServiceImpl extends ServiceImpl<EmsWorkflowNodeMapper, EmsWorkflowNodePO> implements EmsWorkflowNodeService {

    @Override
    public List<EmsWorkflowNodePO> getByWorkflowCode(String workflowCode) {
        QueryWrapper<EmsWorkflowNodePO> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(EmsWorkflowNodePO::getWorkflowCode, workflowCode)
                .eq(EmsWorkflowNodePO::getIsDeleted, false);
        return list(queryWrapper);
    }

    @Override
    public EmsWorkflowNodePO getByWorkflowNodeCode(String workflowNodeCode) {
        QueryWrapper<EmsWorkflowNodePO> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(EmsWorkflowNodePO::getWorkflowNodeCode, workflowNodeCode)
                .eq(EmsWorkflowNodePO::getIsDeleted, false);
        return getOne(queryWrapper);
    }

    @Override
    public EmsWorkflowNodePO getNextNode(String workflowCode, Integer serialNum) {
        QueryWrapper<EmsWorkflowNodePO> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(EmsWorkflowNodePO::getWorkflowCode, workflowCode)
                .gt(EmsWorkflowNodePO::getSerialNum, serialNum)
                .eq(EmsWorkflowNodePO::getIsDeleted, false)
                .orderByAsc(EmsWorkflowNodePO::getSerialNum);
        return getOne(queryWrapper);
    }

    @Override
    public void softDeleteByWorkflowCode(String workflowCode) {
        UpdateWrapper<EmsWorkflowNodePO> updateWrapper = new UpdateWrapper<>();
        updateWrapper.lambda().set(EmsWorkflowNodePO::getIsDeleted, true)
                .eq(EmsWorkflowNodePO::getWorkflowCode, workflowCode)
                .eq(EmsWorkflowNodePO::getIsDeleted, false);
        baseMapper.update(null, updateWrapper);
    }

    @Override
    public void softDeleteByWorkflowNodeCode(String workflowNodeCode) {
        UpdateWrapper<EmsWorkflowNodePO> updateWrapper = new UpdateWrapper<>();
        updateWrapper.lambda().set(EmsWorkflowNodePO::getIsDeleted, true)
                .eq(EmsWorkflowNodePO::getWorkflowNodeCode, workflowNodeCode)
                .eq(EmsWorkflowNodePO::getIsDeleted, false);
        baseMapper.update(null, updateWrapper);
    }
}
