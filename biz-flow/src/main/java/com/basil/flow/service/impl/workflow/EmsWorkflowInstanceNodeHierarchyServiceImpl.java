package com.basil.flow.service.impl.workflow;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.basil.flow.mapper.workflow.EmsWorkflowInstanceNodeHierarchyMapper;
import com.basil.flow.model.po.EmsWorkflowInstanceNodeHierarchyPO;
import com.basil.flow.service.workflow.EmsWorkflowInstanceNodeHierarchyService;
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
public class EmsWorkflowInstanceNodeHierarchyServiceImpl extends ServiceImpl<EmsWorkflowInstanceNodeHierarchyMapper, EmsWorkflowInstanceNodeHierarchyPO> implements EmsWorkflowInstanceNodeHierarchyService {

    @Override
    public List<EmsWorkflowInstanceNodeHierarchyPO> getByNodeCode(String workflowInstanceCode, String workflowNodeCode) {
        QueryWrapper<EmsWorkflowInstanceNodeHierarchyPO> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(EmsWorkflowInstanceNodeHierarchyPO::getWorkflowNodeCode, workflowNodeCode)
                .eq(EmsWorkflowInstanceNodeHierarchyPO::getWorkflowInstanceCode, workflowInstanceCode)
                .eq(EmsWorkflowInstanceNodeHierarchyPO::getIsDeleted, false);
        return list(queryWrapper);
    }

    @Override
    public void setNodeHasPosted(String workflowInstanceCode, String workflowNodeCode) {
        UpdateWrapper<EmsWorkflowInstanceNodeHierarchyPO> updateWrapper = new UpdateWrapper<>();
        updateWrapper.lambda().eq(EmsWorkflowInstanceNodeHierarchyPO::getWorkflowNodeCode, workflowNodeCode)
                .eq(EmsWorkflowInstanceNodeHierarchyPO::getWorkflowInstanceCode, workflowInstanceCode)
                .set(EmsWorkflowInstanceNodeHierarchyPO::getPostedFlag, true);
        update(updateWrapper);
    }

    @Override
    public List<EmsWorkflowInstanceNodeHierarchyPO> getByInstanceCodeList(List<String> workflowInstanceCodeList) {
        QueryWrapper<EmsWorkflowInstanceNodeHierarchyPO> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().in(EmsWorkflowInstanceNodeHierarchyPO::getWorkflowInstanceCode, workflowInstanceCodeList)
                .eq(EmsWorkflowInstanceNodeHierarchyPO::getIsDeleted, false);
        return list(queryWrapper);
    }

    @Override
    public List<EmsWorkflowInstanceNodeHierarchyPO> getByInstanceCode(String workflowInstanceCode) {
        QueryWrapper<EmsWorkflowInstanceNodeHierarchyPO> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(EmsWorkflowInstanceNodeHierarchyPO::getWorkflowInstanceCode, workflowInstanceCode)
                .eq(EmsWorkflowInstanceNodeHierarchyPO::getIsDeleted, false);
        return list(queryWrapper);
    }

    @Override
    public EmsWorkflowInstanceNodeHierarchyPO getByInstanceAndHierarchyCode(String workflowInstanceCode, String hierarchyCode) {
        QueryWrapper<EmsWorkflowInstanceNodeHierarchyPO> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(EmsWorkflowInstanceNodeHierarchyPO::getWorkflowInstanceCode, workflowInstanceCode)
                .eq(EmsWorkflowInstanceNodeHierarchyPO::getHierarchyCode, hierarchyCode)
                .eq(EmsWorkflowInstanceNodeHierarchyPO::getIsDeleted, false);
        return getOne(queryWrapper);
    }
}
