package com.basil.flow.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.google.common.collect.Lists;
import com.basil.flow.common.enums.WorkflowStatusEnum;
import com.basil.flow.mapper.WorkflowInstanceNodeRecipientMapper;
import com.basil.flow.model.dto.WorkflowApprovalListParamDTO;
import com.basil.flow.model.po.WorkflowInstanceNodeRecipientPO;
import com.basil.flow.service.WorkflowInstanceNodeRecipientService;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

/**
 * <p>
 * 审批流实例节点接收人处理表 服务实现类
 * </p>
 *
 * @author
 * @since 2026-04-27
 */
@Service
public class WorkflowInstanceNodeRecipientServiceImpl extends ServiceImpl<WorkflowInstanceNodeRecipientMapper, WorkflowInstanceNodeRecipientPO> implements WorkflowInstanceNodeRecipientService {

    @Override
    public WorkflowInstanceNodeRecipientPO getByRecipientCode(String recipientCode, String workflowInstanceCode) {
        QueryWrapper<WorkflowInstanceNodeRecipientPO> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda()
                .eq(WorkflowInstanceNodeRecipientPO::getRecipientCode, recipientCode)
                .eq(WorkflowInstanceNodeRecipientPO::getWorkflowInstanceCode, workflowInstanceCode)
                .eq(WorkflowInstanceNodeRecipientPO::getIsDeleted, false);
        return baseMapper.selectOne(queryWrapper);
    }

    @Override
    public void updateRecipientDealt(String workflowInstanceCode, String recipientCode, String approvalUserCode, String approvalUserName, WorkflowStatusEnum status, String approvalOpinion) {
        UpdateWrapper<WorkflowInstanceNodeRecipientPO> updateWrapper = new UpdateWrapper<>();
        updateWrapper.lambda()
                .set(WorkflowInstanceNodeRecipientPO::getApprovalUserCode, approvalUserCode)
                .set(WorkflowInstanceNodeRecipientPO::getApprovalUserName, approvalUserName)
                .set(WorkflowInstanceNodeRecipientPO::getStatus, status.getCode())
                .set(WorkflowInstanceNodeRecipientPO::getApprovalTime, new Date())
                .set(ObjectUtils.isNotEmpty(approvalOpinion), WorkflowInstanceNodeRecipientPO::getApprovalOpinion, approvalOpinion)
                .eq(WorkflowInstanceNodeRecipientPO::getWorkflowInstanceCode, workflowInstanceCode)
                .eq(WorkflowInstanceNodeRecipientPO::getRecipientCode, recipientCode)
                .eq(WorkflowInstanceNodeRecipientPO::getIsDeleted, false);
        baseMapper.update(null, updateWrapper);
    }

    @Override
    public List<WorkflowInstanceNodeRecipientPO> getByInstanceAndNodeCode(String workflowInstanceCode, String workflowNodeCode) {
        QueryWrapper<WorkflowInstanceNodeRecipientPO> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda()
                .eq(WorkflowInstanceNodeRecipientPO::getWorkflowInstanceCode, workflowInstanceCode)
                .eq(WorkflowInstanceNodeRecipientPO::getWorkflowNodeCode, workflowNodeCode)
                .eq(WorkflowInstanceNodeRecipientPO::getIsDeleted, false);
        return baseMapper.selectList(queryWrapper);
    }

    @Override
    public void updateNotDealtToExpired(String workflowInstanceCode, String workflowNodeCode, WorkflowStatusEnum status, String approvalOpinion) {
        UpdateWrapper<WorkflowInstanceNodeRecipientPO> updateWrapper = new UpdateWrapper<>();
        updateWrapper.lambda()
                .set(WorkflowInstanceNodeRecipientPO::getStatus, status.getCode())
                .set(WorkflowInstanceNodeRecipientPO::getApprovalTime, new Date())
                .set(ObjectUtils.isNotEmpty(approvalOpinion), WorkflowInstanceNodeRecipientPO::getApprovalOpinion, approvalOpinion)
                .eq(WorkflowInstanceNodeRecipientPO::getWorkflowInstanceCode, workflowInstanceCode)
                .eq(WorkflowInstanceNodeRecipientPO::getWorkflowNodeCode, workflowNodeCode)
                .eq(WorkflowInstanceNodeRecipientPO::getStatus, WorkflowStatusEnum.APPROVING.getCode())
                .eq(WorkflowInstanceNodeRecipientPO::getIsDeleted, false);
        baseMapper.update(null, updateWrapper);
    }

    @Override
    public IPage<WorkflowInstanceNodeRecipientPO> getToDoListByAccountCode(WorkflowApprovalListParamDTO paramDTO) {
        Page<WorkflowInstanceNodeRecipientPO> page = new Page<>(paramDTO.getPageNo(), paramDTO.getPageSize());
        return baseMapper.getToDoListByAccountCode(page, paramDTO);
    }

    @Override
    public IPage<WorkflowInstanceNodeRecipientPO> getDoneListByAccountCode(String associationCode, String accountCode, Integer pageNo, Integer pageSize) {
        QueryWrapper<WorkflowInstanceNodeRecipientPO> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda()
                .eq(WorkflowInstanceNodeRecipientPO::getApprovalUserCode, accountCode)
                .in(WorkflowInstanceNodeRecipientPO::getStatus, Lists.newArrayList(WorkflowStatusEnum.APPROVED.getCode(), WorkflowStatusEnum.REJECTED.getCode()))
                .eq(WorkflowInstanceNodeRecipientPO::getIsDeleted, false)
                .orderByDesc(WorkflowInstanceNodeRecipientPO::getId);
        return baseMapper.selectPage(new Page<>(pageNo, pageSize), queryWrapper);
    }

    @Override
    public List<WorkflowInstanceNodeRecipientPO> getByInstanceCodeList(List<String> workflowInstanceCodeList) {
        if (ObjectUtils.isEmpty(workflowInstanceCodeList)) {
            return new java.util.ArrayList<>();
        }
        QueryWrapper<WorkflowInstanceNodeRecipientPO> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda()
                .in(WorkflowInstanceNodeRecipientPO::getWorkflowInstanceCode, workflowInstanceCodeList)
                .eq(WorkflowInstanceNodeRecipientPO::getIsDeleted, false);
        return baseMapper.selectList(queryWrapper);
    }

    @Override
    public List<WorkflowInstanceNodeRecipientPO> getByInstanceCode(String workflowInstanceCode) {
        QueryWrapper<WorkflowInstanceNodeRecipientPO> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda()
                .eq(WorkflowInstanceNodeRecipientPO::getWorkflowInstanceCode, workflowInstanceCode)
                .eq(WorkflowInstanceNodeRecipientPO::getIsDeleted, false);
        return baseMapper.selectList(queryWrapper);
    }

    @Override
    public List<WorkflowInstanceNodeRecipientPO> getByInstanceAndRecipientCode(String workflowInstanceCode, List<String> recipientCodeList) {
        QueryWrapper<WorkflowInstanceNodeRecipientPO> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda()
                .eq(WorkflowInstanceNodeRecipientPO::getWorkflowInstanceCode, workflowInstanceCode)
                .in(WorkflowInstanceNodeRecipientPO::getRecipientCode, recipientCodeList)
                .eq(WorkflowInstanceNodeRecipientPO::getIsDeleted, false);
        return baseMapper.selectList(queryWrapper);
    }

    @Override
    public List<WorkflowInstanceNodeRecipientPO> getApprovingListByInstanceAndNodeCode(String workflowInstanceCode, String workflowNodeCode) {
        QueryWrapper<WorkflowInstanceNodeRecipientPO> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda()
                .eq(WorkflowInstanceNodeRecipientPO::getWorkflowInstanceCode, workflowInstanceCode)
                .in(WorkflowInstanceNodeRecipientPO::getWorkflowNodeCode, workflowNodeCode)
                .eq(WorkflowInstanceNodeRecipientPO::getStatus, WorkflowStatusEnum.APPROVING.getCode())
                .eq(WorkflowInstanceNodeRecipientPO::getIsDeleted, false);
        return baseMapper.selectList(queryWrapper);
    }

    @Override
    public IPage<WorkflowInstanceNodeRecipientPO> getDoneListByAccountCodeDistinct(WorkflowApprovalListParamDTO paramDTO) {
        Page<WorkflowInstanceNodeRecipientPO> page = new Page<>(paramDTO.getPageNo(), paramDTO.getPageSize());
        return baseMapper.selectDoneListWithDistinct(page, paramDTO);
    }

    @Override
    public long countDoneListWithDistinct(WorkflowApprovalListParamDTO paramDTO) {
        return baseMapper.countDoneListWithDistinct(paramDTO);
    }

    @Override
    public void updateApprovalUser(String recipientCode, String workflowInstanceCode, String newApproveUserCode, String newApproveUserName) {
        UpdateWrapper<WorkflowInstanceNodeRecipientPO> updateWrapper = new UpdateWrapper<>();
        updateWrapper.lambda()
                .eq(WorkflowInstanceNodeRecipientPO::getRecipientCode, recipientCode)
                .eq(WorkflowInstanceNodeRecipientPO::getWorkflowInstanceCode, workflowInstanceCode)
                .eq(WorkflowInstanceNodeRecipientPO::getIsDeleted, false)
                .set(WorkflowInstanceNodeRecipientPO::getApprovalUserCode, newApproveUserCode)
                .set(WorkflowInstanceNodeRecipientPO::getApprovalUserName, newApproveUserName);
        baseMapper.update(null, updateWrapper);
    }

    @Override
    public List<WorkflowInstanceNodeRecipientPO> getNodeExpiredRecipientList(String workflowInstanceCode, String workflowNodeCode) {
        QueryWrapper<WorkflowInstanceNodeRecipientPO> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda()
                .eq(WorkflowInstanceNodeRecipientPO::getWorkflowInstanceCode, workflowInstanceCode)
                .eq(WorkflowInstanceNodeRecipientPO::getWorkflowNodeCode, workflowNodeCode)
                .eq(WorkflowInstanceNodeRecipientPO::getStatus, WorkflowStatusEnum.INVALID.getCode())
                .eq(WorkflowInstanceNodeRecipientPO::getIsDeleted, false);
        return list(queryWrapper);
    }
}
