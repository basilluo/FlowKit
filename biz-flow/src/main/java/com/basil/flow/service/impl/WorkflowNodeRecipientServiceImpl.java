package com.basil.flow.service.impl;

import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.basil.flow.mapper.WorkflowNodeRecipientMapper;
import com.basil.flow.model.po.WorkflowNodeRecipientPO;
import com.basil.flow.service.WorkflowNodeRecipientService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * <p>
 * 审批流程节点接收者表 服务实现类
 * </p>
 *
 * @author
 * @since 2026-04-27
 */
@Service
public class WorkflowNodeRecipientServiceImpl extends ServiceImpl<WorkflowNodeRecipientMapper, WorkflowNodeRecipientPO> implements WorkflowNodeRecipientService {

    @Override
    public List<WorkflowNodeRecipientPO> getByWorkflowNodeList(List<String> nodeCodeList) {
        QueryWrapper<WorkflowNodeRecipientPO> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda()
                .in(WorkflowNodeRecipientPO::getWorkflowNodeCode, nodeCodeList)
                .eq(WorkflowNodeRecipientPO::getIsDeleted, false);
        return list(queryWrapper);
    }

    @Override
    public List<WorkflowNodeRecipientPO> getByWorkflowNodeCode(String workflowNodeCode) {
        QueryWrapper<WorkflowNodeRecipientPO> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda()
                .eq(WorkflowNodeRecipientPO::getWorkflowNodeCode, workflowNodeCode)
                .eq(WorkflowNodeRecipientPO::getIsDeleted, false);
        return list(queryWrapper);
    }

    @Override
    public void softDeleteByWorkflowNodeCodes(List<String> workflowNodeCodes) {
        if (ObjectUtil.isEmpty(workflowNodeCodes)) {
            return;
        }
        UpdateWrapper<WorkflowNodeRecipientPO> updateWrapper = new UpdateWrapper<>();
        updateWrapper.lambda().set(WorkflowNodeRecipientPO::getIsDeleted, true)
                .in(WorkflowNodeRecipientPO::getWorkflowNodeCode, workflowNodeCodes)
                .eq(WorkflowNodeRecipientPO::getIsDeleted, false);
        baseMapper.update(null, updateWrapper);
    }

    @Override
    public void softDeleteByWorkflowNodeCode(String workflowNodeCode) {
        UpdateWrapper<WorkflowNodeRecipientPO> updateWrapper = new UpdateWrapper<>();
        updateWrapper.lambda().set(WorkflowNodeRecipientPO::getIsDeleted, true)
                .eq(WorkflowNodeRecipientPO::getWorkflowNodeCode, workflowNodeCode)
                .eq(WorkflowNodeRecipientPO::getIsDeleted, false);
        baseMapper.update(null, updateWrapper);
    }
}
