package com.basil.flow.service.impl.workflow;

import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.basil.flow.common.enums.WorkflowStatusEnum;
import com.basil.flow.mapper.workflow.EmsWorkflowInstanceNodeMapper;
import com.basil.flow.model.po.EmsWorkflowInstanceNodePO;
import com.basil.flow.service.workflow.EmsWorkflowInstanceNodeService;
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
public class EmsWorkflowInstanceNodeServiceImpl extends ServiceImpl<EmsWorkflowInstanceNodeMapper, EmsWorkflowInstanceNodePO> implements EmsWorkflowInstanceNodeService {

    @Override
    public void updateStatus(String workflowInstanceCode, String workflowNodeCode, WorkflowStatusEnum statusEnum, Date arriveTime, Date dealTime) {
        UpdateWrapper<EmsWorkflowInstanceNodePO> updateWrapper = new UpdateWrapper<>();
        updateWrapper.lambda()
                .eq(EmsWorkflowInstanceNodePO::getWorkflowInstanceCode, workflowInstanceCode)
                .eq(EmsWorkflowInstanceNodePO::getWorkflowNodeCode, workflowNodeCode)
                .eq(EmsWorkflowInstanceNodePO::getIsDeleted, false)
                .set(EmsWorkflowInstanceNodePO::getNodeStatus, statusEnum.getCode())
                .set(ObjectUtil.isNotEmpty(arriveTime), EmsWorkflowInstanceNodePO::getNodeArrivalTime, arriveTime)
                .set(ObjectUtil.isNotEmpty(dealTime), EmsWorkflowInstanceNodePO::getNodeDealTime, dealTime)
                .set(EmsWorkflowInstanceNodePO::getGmtModified, new Date());
        this.update(updateWrapper);
    }

    @Override
    public void updateNotDealtNodeToExpired(String workflowInstanceCode, List<String> nodeCodeList, WorkflowStatusEnum statusEnum) {
        UpdateWrapper<EmsWorkflowInstanceNodePO> updateWrapper = new UpdateWrapper<>();
        updateWrapper.lambda()
                .eq(EmsWorkflowInstanceNodePO::getWorkflowInstanceCode, workflowInstanceCode)
                .in(EmsWorkflowInstanceNodePO::getWorkflowNodeCode, nodeCodeList)
                .eq(EmsWorkflowInstanceNodePO::getIsDeleted, false)
                .set(EmsWorkflowInstanceNodePO::getNodeStatus, statusEnum.getCode())
                .set(EmsWorkflowInstanceNodePO::getGmtModified, new Date());
        this.update(updateWrapper);
    }

    @Override
    public List<EmsWorkflowInstanceNodePO> getByInstanceCodeList(List<String> workflowInstanceCodeList) {
        QueryWrapper<EmsWorkflowInstanceNodePO> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda()
                .in(EmsWorkflowInstanceNodePO::getWorkflowInstanceCode, workflowInstanceCodeList)
                .eq(EmsWorkflowInstanceNodePO::getIsDeleted, false)
                .orderByAsc(EmsWorkflowInstanceNodePO::getId);
        return this.list(queryWrapper);
    }

    @Override
    public List<EmsWorkflowInstanceNodePO> getByInstanceCode(String workflowInstanceCode) {
        QueryWrapper<EmsWorkflowInstanceNodePO> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda()
                .eq(EmsWorkflowInstanceNodePO::getWorkflowInstanceCode, workflowInstanceCode)
                .eq(EmsWorkflowInstanceNodePO::getIsDeleted, false)
                .orderByAsc(EmsWorkflowInstanceNodePO::getId);
        return this.list(queryWrapper);
    }

    @Override
    public List<EmsWorkflowInstanceNodePO> getApprovingByInstanceCodeList(List<String> instanceCodes) {
        if (ObjectUtil.isEmpty(instanceCodes)) {
            return Collections.emptyList();
        }
        QueryWrapper<EmsWorkflowInstanceNodePO> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda()
                .in(EmsWorkflowInstanceNodePO::getWorkflowInstanceCode, instanceCodes)
                .eq(EmsWorkflowInstanceNodePO::getIsDeleted, false)
                .eq(EmsWorkflowInstanceNodePO::getNodeStatus, WorkflowStatusEnum.APPROVING.getCode())
                .orderByAsc(EmsWorkflowInstanceNodePO::getId);
        return this.list(queryWrapper);
    }
}
