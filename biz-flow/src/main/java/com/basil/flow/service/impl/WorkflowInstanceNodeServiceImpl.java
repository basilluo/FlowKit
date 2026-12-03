package com.basil.flow.service.impl;

import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.basil.flow.common.enums.WorkflowStatusEnum;
import com.basil.flow.mapper.WorkflowInstanceNodeMapper;
import com.basil.flow.model.po.WorkflowInstanceNodePO;
import com.basil.flow.service.WorkflowInstanceNodeService;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.Date;
import java.util.List;

/**
 * <p>
 * 审批流实例节点表(节点级别) 服务实现类
 * </p>
 *
 * @author
 * @since 2026-05-08
 */
@Service
public class WorkflowInstanceNodeServiceImpl extends ServiceImpl<WorkflowInstanceNodeMapper, WorkflowInstanceNodePO> implements WorkflowInstanceNodeService {

    @Override
    public void updateStatus(String workflowInstanceCode, String workflowNodeCode, WorkflowStatusEnum statusEnum, Date arriveTime, Date dealTime) {
        UpdateWrapper<WorkflowInstanceNodePO> updateWrapper = new UpdateWrapper<>();
        updateWrapper.lambda()
                .eq(WorkflowInstanceNodePO::getWorkflowInstanceCode, workflowInstanceCode)
                .eq(WorkflowInstanceNodePO::getWorkflowNodeCode, workflowNodeCode)
                .eq(WorkflowInstanceNodePO::getIsDeleted, false)
                .set(WorkflowInstanceNodePO::getNodeStatus, statusEnum.getCode())
                .set(ObjectUtil.isNotEmpty(arriveTime), WorkflowInstanceNodePO::getNodeArrivalTime, arriveTime)
                .set(ObjectUtil.isNotEmpty(dealTime), WorkflowInstanceNodePO::getNodeDealTime, dealTime)
                .set(WorkflowInstanceNodePO::getGmtModified, new Date());
        this.update(updateWrapper);
    }

    @Override
    public void updateNotDealtNodeToExpired(String workflowInstanceCode, List<String> nodeCodeList, WorkflowStatusEnum statusEnum) {
        UpdateWrapper<WorkflowInstanceNodePO> updateWrapper = new UpdateWrapper<>();
        updateWrapper.lambda()
                .eq(WorkflowInstanceNodePO::getWorkflowInstanceCode, workflowInstanceCode)
                .in(WorkflowInstanceNodePO::getWorkflowNodeCode, nodeCodeList)
                .eq(WorkflowInstanceNodePO::getIsDeleted, false)
                .set(WorkflowInstanceNodePO::getNodeStatus, statusEnum.getCode())
                .set(WorkflowInstanceNodePO::getGmtModified, new Date());
        this.update(updateWrapper);
    }

    @Override
    public List<WorkflowInstanceNodePO> getByInstanceCodeList(List<String> workflowInstanceCodeList) {
        QueryWrapper<WorkflowInstanceNodePO> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda()
                .in(WorkflowInstanceNodePO::getWorkflowInstanceCode, workflowInstanceCodeList)
                .eq(WorkflowInstanceNodePO::getIsDeleted, false)
                .orderByAsc(WorkflowInstanceNodePO::getId);
        return this.list(queryWrapper);
    }

    @Override
    public List<WorkflowInstanceNodePO> getByInstanceCode(String workflowInstanceCode) {
        QueryWrapper<WorkflowInstanceNodePO> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda()
                .eq(WorkflowInstanceNodePO::getWorkflowInstanceCode, workflowInstanceCode)
                .eq(WorkflowInstanceNodePO::getIsDeleted, false)
                .orderByAsc(WorkflowInstanceNodePO::getId);
        return this.list(queryWrapper);
    }

    @Override
    public List<WorkflowInstanceNodePO> getApprovingByInstanceCodeList(List<String> instanceCodes) {
        if (ObjectUtil.isEmpty(instanceCodes)) {
            return Collections.emptyList();
        }
        QueryWrapper<WorkflowInstanceNodePO> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda()
                .in(WorkflowInstanceNodePO::getWorkflowInstanceCode, instanceCodes)
                .eq(WorkflowInstanceNodePO::getIsDeleted, false)
                .eq(WorkflowInstanceNodePO::getNodeStatus, WorkflowStatusEnum.APPROVING.getCode())
                .orderByAsc(WorkflowInstanceNodePO::getId);
        return this.list(queryWrapper);
    }
}
