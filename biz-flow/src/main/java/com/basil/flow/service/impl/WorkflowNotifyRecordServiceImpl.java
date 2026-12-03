package com.basil.flow.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.basil.flow.mapper.WorkflowNotifyRecordMapper;
import com.basil.flow.model.dto.WorkflowApprovalListParamDTO;
import com.basil.flow.model.po.WorkflowNotifyRecordPO;
import com.basil.flow.service.WorkflowNotifyRecordService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * <p>
 * 审批抄送通知表 服务实现类
 * </p>
 *
 * @author
 * @since 2026-04-27
 */
@Service
public class WorkflowNotifyRecordServiceImpl extends ServiceImpl<WorkflowNotifyRecordMapper, WorkflowNotifyRecordPO> implements WorkflowNotifyRecordService {

    @Override
    public IPage<WorkflowNotifyRecordPO> getListByAccountCode(String associationCode, String accountCode, Integer pageNo, Integer pageSize) {
        Page<WorkflowNotifyRecordPO> page = new Page<>(pageNo, pageSize);
        QueryWrapper<WorkflowNotifyRecordPO> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda()
                .eq(WorkflowNotifyRecordPO::getNotifyUserCode, accountCode)
                .eq(WorkflowNotifyRecordPO::getIsDeleted, false)
                .orderByDesc(WorkflowNotifyRecordPO::getId);

        return this.page(page, queryWrapper);
    }

    @Override
    public List<WorkflowNotifyRecordPO> getByInstanceAndNotifyCode(String workflowInstanceCode, List<String> notifyCodeList) {
        QueryWrapper<WorkflowNotifyRecordPO> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda()
                .eq(WorkflowNotifyRecordPO::getWorkflowInstanceCode, workflowInstanceCode)
                .in(WorkflowNotifyRecordPO::getNotifyUserCode, notifyCodeList)
                .eq(WorkflowNotifyRecordPO::getIsDeleted, false);
        return this.list(queryWrapper);
    }

    @Override
    public List<WorkflowNotifyRecordPO> getByInstanceAndNodeCode(String workflowInstanceCode, String workflowNodeCode) {
        QueryWrapper<WorkflowNotifyRecordPO> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda()
                .eq(WorkflowNotifyRecordPO::getWorkflowInstanceCode, workflowInstanceCode)
                .eq(WorkflowNotifyRecordPO::getWorkflowNodeCode, workflowNodeCode)
                .eq(WorkflowNotifyRecordPO::getIsDeleted, false);
        return this.list(queryWrapper);
    }

    @Override
    public List<WorkflowNotifyRecordPO> getAccountNotifyListInInstance(String workflowInstanceCode, String accountCode) {
        QueryWrapper<WorkflowNotifyRecordPO> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda()
                .eq(WorkflowNotifyRecordPO::getWorkflowInstanceCode, workflowInstanceCode)
                .eq(WorkflowNotifyRecordPO::getNotifyUserCode, accountCode)
                .eq(WorkflowNotifyRecordPO::getIsDeleted, false);
        return this.list(queryWrapper);
    }

    @Override
    public List<WorkflowNotifyRecordPO> getByInstanceCode(String workflowInstanceCode) {
        QueryWrapper<WorkflowNotifyRecordPO> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda()
                .eq(WorkflowNotifyRecordPO::getWorkflowInstanceCode, workflowInstanceCode)
                .eq(WorkflowNotifyRecordPO::getIsDeleted, false);
        return this.list(queryWrapper);
    }

    @Override
    public IPage<WorkflowNotifyRecordPO> getListByAccountCodedDistinct(WorkflowApprovalListParamDTO paramDTO) {
        Page<WorkflowNotifyRecordPO> page = new Page<>(paramDTO.getPageNo(), paramDTO.getPageSize());
        return baseMapper.getListByAccountCodedDistinct(page, paramDTO);

    }
}
