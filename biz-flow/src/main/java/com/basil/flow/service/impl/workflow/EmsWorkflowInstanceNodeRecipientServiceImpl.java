package com.basil.flow.service.impl.workflow;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.google.common.collect.Lists;
import com.basil.flow.common.enums.WorkflowStatusEnum;
import com.basil.flow.mapper.workflow.EmsWorkflowInstanceNodeRecipientMapper;
import com.basil.flow.model.dto.WorkflowApprovalListParamDTO;
import com.basil.flow.model.po.EmsWorkflowInstanceNodeRecipientPO;
import com.basil.flow.service.workflow.EmsWorkflowInstanceNodeRecipientService;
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
public class EmsWorkflowInstanceNodeRecipientServiceImpl extends ServiceImpl<EmsWorkflowInstanceNodeRecipientMapper, EmsWorkflowInstanceNodeRecipientPO> implements EmsWorkflowInstanceNodeRecipientService {

    @Override
    public EmsWorkflowInstanceNodeRecipientPO getByRecipientCode(String recipientCode, String workflowInstanceCode) {
        QueryWrapper<EmsWorkflowInstanceNodeRecipientPO> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda()
                .eq(EmsWorkflowInstanceNodeRecipientPO::getRecipientCode, recipientCode)
                .eq(EmsWorkflowInstanceNodeRecipientPO::getWorkflowInstanceCode, workflowInstanceCode)
                .eq(EmsWorkflowInstanceNodeRecipientPO::getIsDeleted, false);
        return baseMapper.selectOne(queryWrapper);
    }

    @Override
    public void updateRecipientDealt(String workflowInstanceCode, String recipientCode, String approvalUserCode, String approvalUserName, WorkflowStatusEnum status, String approvalOpinion) {
        UpdateWrapper<EmsWorkflowInstanceNodeRecipientPO> updateWrapper = new UpdateWrapper<>();
        updateWrapper.lambda()
                .set(EmsWorkflowInstanceNodeRecipientPO::getApprovalUserCode, approvalUserCode)
                .set(EmsWorkflowInstanceNodeRecipientPO::getApprovalUserName, approvalUserName)
                .set(EmsWorkflowInstanceNodeRecipientPO::getStatus, status.getCode())
                .set(EmsWorkflowInstanceNodeRecipientPO::getApprovalTime, new Date())
                .set(ObjectUtils.isNotEmpty(approvalOpinion), EmsWorkflowInstanceNodeRecipientPO::getApprovalOpinion, approvalOpinion)
                .eq(EmsWorkflowInstanceNodeRecipientPO::getWorkflowInstanceCode, workflowInstanceCode)
                .eq(EmsWorkflowInstanceNodeRecipientPO::getRecipientCode, recipientCode)
                .eq(EmsWorkflowInstanceNodeRecipientPO::getIsDeleted, false);
        baseMapper.update(null, updateWrapper);
    }

    @Override
    public List<EmsWorkflowInstanceNodeRecipientPO> getByInstanceAndNodeCode(String workflowInstanceCode, String workflowNodeCode) {
        QueryWrapper<EmsWorkflowInstanceNodeRecipientPO> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda()
                .eq(EmsWorkflowInstanceNodeRecipientPO::getWorkflowInstanceCode, workflowInstanceCode)
                .eq(EmsWorkflowInstanceNodeRecipientPO::getWorkflowNodeCode, workflowNodeCode)
                .eq(EmsWorkflowInstanceNodeRecipientPO::getIsDeleted, false);
        return baseMapper.selectList(queryWrapper);
    }

    @Override
    public void updateNotDealtToExpired(String workflowInstanceCode, String workflowNodeCode, WorkflowStatusEnum status, String approvalOpinion) {
        UpdateWrapper<EmsWorkflowInstanceNodeRecipientPO> updateWrapper = new UpdateWrapper<>();
        updateWrapper.lambda()
                .set(EmsWorkflowInstanceNodeRecipientPO::getStatus, status.getCode())
                .set(EmsWorkflowInstanceNodeRecipientPO::getApprovalTime, new Date())
                .set(ObjectUtils.isNotEmpty(approvalOpinion), EmsWorkflowInstanceNodeRecipientPO::getApprovalOpinion, approvalOpinion)
                .eq(EmsWorkflowInstanceNodeRecipientPO::getWorkflowInstanceCode, workflowInstanceCode)
                .eq(EmsWorkflowInstanceNodeRecipientPO::getWorkflowNodeCode, workflowNodeCode)
                .eq(EmsWorkflowInstanceNodeRecipientPO::getStatus, WorkflowStatusEnum.APPROVING.getCode())
                .eq(EmsWorkflowInstanceNodeRecipientPO::getIsDeleted, false);
        baseMapper.update(null, updateWrapper);
    }

    @Override
    public IPage<EmsWorkflowInstanceNodeRecipientPO> getToDoListByAccountCode(WorkflowApprovalListParamDTO paramDTO) {
        Page<EmsWorkflowInstanceNodeRecipientPO> page = new Page<>(paramDTO.getPageNo(), paramDTO.getPageSize());
        return baseMapper.getToDoListByAccountCode(page, paramDTO);
    }

    @Override
    public IPage<EmsWorkflowInstanceNodeRecipientPO> getDoneListByAccountCode(String associationCode, String accountCode, Integer pageNo, Integer pageSize) {
        QueryWrapper<EmsWorkflowInstanceNodeRecipientPO> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda()
                .eq(EmsWorkflowInstanceNodeRecipientPO::getApprovalUserCode, accountCode)
                .eq(EmsWorkflowInstanceNodeRecipientPO::getAssociationCode, associationCode)
                .in(EmsWorkflowInstanceNodeRecipientPO::getStatus, Lists.newArrayList(WorkflowStatusEnum.APPROVED.getCode(), WorkflowStatusEnum.REJECTED.getCode()))
                .eq(EmsWorkflowInstanceNodeRecipientPO::getIsDeleted, false)
                .orderByDesc(EmsWorkflowInstanceNodeRecipientPO::getId);
        return baseMapper.selectPage(new Page<>(pageNo, pageSize), queryWrapper);
    }

    @Override
    public List<EmsWorkflowInstanceNodeRecipientPO> getByInstanceCodeList(List<String> workflowInstanceCodeList) {
        if(ObjectUtils.isEmpty(workflowInstanceCodeList)){
            return new java.util.ArrayList<>();
        }
        QueryWrapper<EmsWorkflowInstanceNodeRecipientPO> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda()
                .in(EmsWorkflowInstanceNodeRecipientPO::getWorkflowInstanceCode, workflowInstanceCodeList)
                .eq(EmsWorkflowInstanceNodeRecipientPO::getIsDeleted, false);
        return baseMapper.selectList(queryWrapper);
    }

    @Override
    public List<EmsWorkflowInstanceNodeRecipientPO> getByInstanceCode(String workflowInstanceCode) {
        QueryWrapper<EmsWorkflowInstanceNodeRecipientPO> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda()
                .eq(EmsWorkflowInstanceNodeRecipientPO::getWorkflowInstanceCode, workflowInstanceCode)
                .eq(EmsWorkflowInstanceNodeRecipientPO::getIsDeleted, false);
        return baseMapper.selectList(queryWrapper);
    }

    @Override
    public List<EmsWorkflowInstanceNodeRecipientPO> getByInstanceAndRecipientCode(String workflowInstanceCode, List<String> recipientCodeList) {
        QueryWrapper<EmsWorkflowInstanceNodeRecipientPO> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda()
                .eq(EmsWorkflowInstanceNodeRecipientPO::getWorkflowInstanceCode, workflowInstanceCode)
                .in(EmsWorkflowInstanceNodeRecipientPO::getRecipientCode, recipientCodeList)
                .eq(EmsWorkflowInstanceNodeRecipientPO::getIsDeleted, false);
        return baseMapper.selectList(queryWrapper);
    }

    @Override
    public List<EmsWorkflowInstanceNodeRecipientPO> getApprovingListByInstanceAndNodeCode(String workflowInstanceCode, String workflowNodeCode) {
        QueryWrapper<EmsWorkflowInstanceNodeRecipientPO> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda()
                .eq(EmsWorkflowInstanceNodeRecipientPO::getWorkflowInstanceCode, workflowInstanceCode)
                .in(EmsWorkflowInstanceNodeRecipientPO::getWorkflowNodeCode, workflowNodeCode)
                .eq(EmsWorkflowInstanceNodeRecipientPO::getStatus, WorkflowStatusEnum.APPROVING.getCode())
                .eq(EmsWorkflowInstanceNodeRecipientPO::getIsDeleted, false);
        return baseMapper.selectList(queryWrapper);
    }

    @Override
    public IPage<EmsWorkflowInstanceNodeRecipientPO> getDoneListByAccountCodeDistinct(WorkflowApprovalListParamDTO paramDTO) {
        Page<EmsWorkflowInstanceNodeRecipientPO> page = new Page<>(paramDTO.getPageNo(), paramDTO.getPageSize());
        return baseMapper.selectDoneListWithDistinct(page, paramDTO);
    }

    @Override
    public long countDoneListWithDistinct(WorkflowApprovalListParamDTO paramDTO) {
        return baseMapper.countDoneListWithDistinct(paramDTO);
    }

    @Override
    public void updateApprovalUser(String recipientCode, String workflowInstanceCode, String newApproveUserCode, String newApproveUserName) {
        UpdateWrapper<EmsWorkflowInstanceNodeRecipientPO> updateWrapper = new UpdateWrapper<>();
        updateWrapper.lambda()
                .eq(EmsWorkflowInstanceNodeRecipientPO::getRecipientCode, recipientCode)
                .eq(EmsWorkflowInstanceNodeRecipientPO::getWorkflowInstanceCode, workflowInstanceCode)
                .eq(EmsWorkflowInstanceNodeRecipientPO::getIsDeleted, false)
                .set(EmsWorkflowInstanceNodeRecipientPO::getApprovalUserCode, newApproveUserCode)
                .set(EmsWorkflowInstanceNodeRecipientPO::getApprovalUserName, newApproveUserName);
        baseMapper.update(null, updateWrapper);
    }

    @Override
    public List<EmsWorkflowInstanceNodeRecipientPO> getNodeExpiredRecipientList(String workflowInstanceCode, String workflowNodeCode) {
        QueryWrapper<EmsWorkflowInstanceNodeRecipientPO> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda()
                .eq(EmsWorkflowInstanceNodeRecipientPO::getWorkflowInstanceCode, workflowInstanceCode)
                .eq(EmsWorkflowInstanceNodeRecipientPO::getWorkflowNodeCode, workflowNodeCode)
                .eq(EmsWorkflowInstanceNodeRecipientPO::getStatus, WorkflowStatusEnum.INVALID.getCode())
                .eq(EmsWorkflowInstanceNodeRecipientPO::getIsDeleted, false);
        return list(queryWrapper);
    }
}
