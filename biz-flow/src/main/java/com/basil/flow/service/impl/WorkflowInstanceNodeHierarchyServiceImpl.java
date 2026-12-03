package com.basil.flow.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.basil.flow.mapper.WorkflowInstanceNodeHierarchyMapper;
import com.basil.flow.model.po.WorkflowInstanceNodeHierarchyPO;
import com.basil.flow.service.WorkflowInstanceNodeHierarchyService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * <p>
 * 审批流程实例节点审批层次表 服务实现类
 * </p>
 *
 * @author
 * @since 2026-04-27
 */
@Service
public class WorkflowInstanceNodeHierarchyServiceImpl extends ServiceImpl<WorkflowInstanceNodeHierarchyMapper, WorkflowInstanceNodeHierarchyPO> implements WorkflowInstanceNodeHierarchyService {

    @Override
    public List<WorkflowInstanceNodeHierarchyPO> getByNodeCode(String workflowInstanceCode, String workflowNodeCode) {
        QueryWrapper<WorkflowInstanceNodeHierarchyPO> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(WorkflowInstanceNodeHierarchyPO::getWorkflowNodeCode, workflowNodeCode)
                .eq(WorkflowInstanceNodeHierarchyPO::getWorkflowInstanceCode, workflowInstanceCode)
                .eq(WorkflowInstanceNodeHierarchyPO::getIsDeleted, false);
        return list(queryWrapper);
    }

    @Override
    public void setNodeHasPosted(String workflowInstanceCode, String workflowNodeCode) {
        UpdateWrapper<WorkflowInstanceNodeHierarchyPO> updateWrapper = new UpdateWrapper<>();
        updateWrapper.lambda().eq(WorkflowInstanceNodeHierarchyPO::getWorkflowNodeCode, workflowNodeCode)
                .eq(WorkflowInstanceNodeHierarchyPO::getWorkflowInstanceCode, workflowInstanceCode)
                .set(WorkflowInstanceNodeHierarchyPO::getPostedFlag, true);
        update(updateWrapper);
    }

    @Override
    public List<WorkflowInstanceNodeHierarchyPO> getByInstanceCodeList(List<String> workflowInstanceCodeList) {
        QueryWrapper<WorkflowInstanceNodeHierarchyPO> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().in(WorkflowInstanceNodeHierarchyPO::getWorkflowInstanceCode, workflowInstanceCodeList)
                .eq(WorkflowInstanceNodeHierarchyPO::getIsDeleted, false);
        return list(queryWrapper);
    }

    @Override
    public List<WorkflowInstanceNodeHierarchyPO> getByInstanceCode(String workflowInstanceCode) {
        QueryWrapper<WorkflowInstanceNodeHierarchyPO> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(WorkflowInstanceNodeHierarchyPO::getWorkflowInstanceCode, workflowInstanceCode)
                .eq(WorkflowInstanceNodeHierarchyPO::getIsDeleted, false);
        return list(queryWrapper);
    }

    @Override
    public WorkflowInstanceNodeHierarchyPO getByInstanceAndHierarchyCode(String workflowInstanceCode, String hierarchyCode) {
        QueryWrapper<WorkflowInstanceNodeHierarchyPO> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(WorkflowInstanceNodeHierarchyPO::getWorkflowInstanceCode, workflowInstanceCode)
                .eq(WorkflowInstanceNodeHierarchyPO::getHierarchyCode, hierarchyCode)
                .eq(WorkflowInstanceNodeHierarchyPO::getIsDeleted, false);
        return getOne(queryWrapper);
    }
}
