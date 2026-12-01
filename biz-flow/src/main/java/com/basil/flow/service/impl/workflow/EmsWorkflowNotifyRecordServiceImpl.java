package com.basil.flow.service.impl.workflow;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.basil.flow.mapper.workflow.EmsWorkflowNotifyRecordMapper;
import com.basil.flow.model.dto.WorkflowApprovalListParamDTO;
import com.basil.flow.model.po.EmsWorkflowNotifyRecordPO;
import com.basil.flow.service.workflow.EmsWorkflowNotifyRecordService;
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
public class EmsWorkflowNotifyRecordServiceImpl extends ServiceImpl<EmsWorkflowNotifyRecordMapper, EmsWorkflowNotifyRecordPO> implements EmsWorkflowNotifyRecordService {

    @Override
    public IPage<EmsWorkflowNotifyRecordPO> getListByAccountCode(String associationCode, String accountCode, Integer pageNo, Integer pageSize) {
        Page<EmsWorkflowNotifyRecordPO> page = new Page<>(pageNo, pageSize);
        QueryWrapper<EmsWorkflowNotifyRecordPO> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda()
                .eq(EmsWorkflowNotifyRecordPO::getAssociationCode, associationCode)
                .eq(EmsWorkflowNotifyRecordPO::getNotifyUserCode, accountCode)
                .eq(EmsWorkflowNotifyRecordPO::getIsDeleted, false)
                .orderByDesc(EmsWorkflowNotifyRecordPO::getId);

        return this.page(page, queryWrapper);
    }

    @Override
    public List<EmsWorkflowNotifyRecordPO> getByInstanceAndNotifyCode(String workflowInstanceCode, List<String> notifyCodeList) {
        QueryWrapper<EmsWorkflowNotifyRecordPO> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda()
                .eq(EmsWorkflowNotifyRecordPO::getWorkflowInstanceCode, workflowInstanceCode)
                .in(EmsWorkflowNotifyRecordPO::getNotifyUserCode, notifyCodeList)
                .eq(EmsWorkflowNotifyRecordPO::getIsDeleted, false);
        return this.list(queryWrapper);
    }

    @Override
    public List<EmsWorkflowNotifyRecordPO> getByInstanceAndNodeCode(String workflowInstanceCode, String workflowNodeCode) {
        QueryWrapper<EmsWorkflowNotifyRecordPO> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda()
                .eq(EmsWorkflowNotifyRecordPO::getWorkflowInstanceCode, workflowInstanceCode)
                .eq(EmsWorkflowNotifyRecordPO::getWorkflowNodeCode, workflowNodeCode)
                .eq(EmsWorkflowNotifyRecordPO::getIsDeleted, false);
        return this.list(queryWrapper);
    }

    @Override
    public List<EmsWorkflowNotifyRecordPO> getAccountNotifyListInInstance(String workflowInstanceCode, String accountCode) {
        QueryWrapper<EmsWorkflowNotifyRecordPO> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda()
                .eq(EmsWorkflowNotifyRecordPO::getWorkflowInstanceCode, workflowInstanceCode)
                .eq(EmsWorkflowNotifyRecordPO::getNotifyUserCode, accountCode)
                .eq(EmsWorkflowNotifyRecordPO::getIsDeleted, false);
        return this.list(queryWrapper);
    }

    @Override
    public List<EmsWorkflowNotifyRecordPO> getByInstanceCode(String workflowInstanceCode) {
        QueryWrapper<EmsWorkflowNotifyRecordPO> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda()
                .eq(EmsWorkflowNotifyRecordPO::getWorkflowInstanceCode, workflowInstanceCode)
                .eq(EmsWorkflowNotifyRecordPO::getIsDeleted, false);
        return this.list(queryWrapper);
    }

    @Override
    public IPage<EmsWorkflowNotifyRecordPO> getListByAccountCodedDistinct(WorkflowApprovalListParamDTO paramDTO) {
        Page<EmsWorkflowNotifyRecordPO> page = new Page<>(paramDTO.getPageNo(), paramDTO.getPageSize());
        return baseMapper.getListByAccountCodedDistinct(page, paramDTO);

    }
}
