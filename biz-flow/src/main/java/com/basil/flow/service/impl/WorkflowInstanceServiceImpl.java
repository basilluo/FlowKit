package com.basil.flow.service.impl;

import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.basil.flow.common.enums.WorkflowStatusEnum;
import com.basil.flow.mapper.WorkflowInstanceMapper;
import com.basil.flow.model.dto.WorkflowApprovalListParamDTO;
import com.basil.flow.model.po.WorkflowInstancePO;
import com.basil.flow.service.WorkflowInstanceService;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * <p>
 * 审批流程实例表 服务实现类
 * </p>
 *
 * @author
 * @since 2026-04-27
 */
@Service
public class WorkflowInstanceServiceImpl extends ServiceImpl<WorkflowInstanceMapper, WorkflowInstancePO> implements WorkflowInstanceService {

    @Override
    public WorkflowInstancePO getByInstanceCode(String workflowInstanceCode) {
        QueryWrapper<WorkflowInstancePO> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(WorkflowInstancePO::getWorkflowInstanceCode, workflowInstanceCode)
                .eq(WorkflowInstancePO::getIsDeleted, false);
        return baseMapper.selectOne(queryWrapper);
    }

    @Override
    public void endWorkflowInstance(String workflowInstanceCode, Integer status, String remark) {
        UpdateWrapper<WorkflowInstancePO> updateWrapper = new UpdateWrapper<>();
        updateWrapper.lambda().eq(WorkflowInstancePO::getWorkflowInstanceCode, workflowInstanceCode)
                .eq(WorkflowInstancePO::getIsDeleted, false)
                .set(WorkflowInstancePO::getDescription, remark)
                .set(WorkflowInstancePO::getStatus, status)
                .set(WorkflowInstancePO::getEndTime, new java.util.Date());
        baseMapper.update(null, updateWrapper);
    }

    @Override
    public List<WorkflowInstancePO> getWorkflowInstanceCodeList(List<String> instanceCodes) {
        QueryWrapper<WorkflowInstancePO> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda()
                .in(WorkflowInstancePO::getWorkflowInstanceCode, instanceCodes)
                .eq(WorkflowInstancePO::getIsDeleted, false);
        return list(queryWrapper);
    }

    @Override
    public WorkflowInstancePO getByInstanceBusinessCode(String workflowInstanceCode) {
        QueryWrapper<WorkflowInstancePO> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(WorkflowInstancePO::getWorkflowInstanceCode, workflowInstanceCode)
                .eq(WorkflowInstancePO::getIsDeleted, false);
        return baseMapper.selectOne(queryWrapper);
    }

    @Override
    public IPage<WorkflowInstancePO> getListBySubmitUser(WorkflowApprovalListParamDTO paramDTO) {
        QueryWrapper<WorkflowInstancePO> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(WorkflowInstancePO::getSubmitUserCode, paramDTO.getSubmitUserCode())
                .eq(WorkflowInstancePO::getIsDeleted, false)
                .eq(ObjectUtil.isNotEmpty(paramDTO.getWorkflowInstanceCode()), WorkflowInstancePO::getWorkflowInstanceCode, paramDTO.getWorkflowInstanceCode())
                .between(ObjectUtil.isNotEmpty(paramDTO.getSubmitTimeStart()), WorkflowInstancePO::getBeginTime, paramDTO.getSubmitTimeStart(), paramDTO.getSubmitTimeEnd())
                .in(ObjectUtil.isNotEmpty(paramDTO.getBusinessTypeList()), WorkflowInstancePO::getBusinessType, paramDTO.getBusinessTypeList())
                .orderByDesc(WorkflowInstancePO::getId);
        return this.page(new Page<>(paramDTO.getPageNo(), paramDTO.getPageSize()), queryWrapper);
    }

    @Override
    public List<WorkflowInstancePO> getByBusinessCodeListAndType(List<String> businessTypeList, List<String> businessCodeList) {
        if (!ObjectUtil.isAllNotEmpty(businessCodeList, businessTypeList)) {
            return new ArrayList<>();
        }
        QueryWrapper<WorkflowInstancePO> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda()
                .in(WorkflowInstancePO::getBusinessType, businessTypeList)
                .in(WorkflowInstancePO::getBusinessCode, businessCodeList)
                .eq(WorkflowInstancePO::getIsDeleted, false)
                .orderByDesc(WorkflowInstancePO::getId);
        return list(queryWrapper);
    }

    @Override
    public List<WorkflowInstancePO> listByBusinessCode(String businessCode) {
        QueryWrapper<WorkflowInstancePO> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda()
                .eq(WorkflowInstancePO::getBusinessCode, businessCode)
                .eq(WorkflowInstancePO::getIsDeleted, false);
        return baseMapper.selectList(queryWrapper);
    }

    @Override
    public List<WorkflowInstancePO> getApprovingList(WorkflowApprovalListParamDTO paramDTO) {
        QueryWrapper<WorkflowInstancePO> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda()
                .in(ObjectUtil.isNotEmpty(paramDTO.getBusinessTypeList()), WorkflowInstancePO::getBusinessType, paramDTO.getBusinessTypeList())
                .eq(WorkflowInstancePO::getStatus, WorkflowStatusEnum.APPROVING.getCode())
                .eq(ObjectUtil.isNotEmpty(paramDTO.getWorkflowInstanceCode()), WorkflowInstancePO::getWorkflowInstanceCode, paramDTO.getWorkflowInstanceCode())
                .eq(ObjectUtil.isNotEmpty(paramDTO.getSubmitUserCode()), WorkflowInstancePO::getSubmitUserCode, paramDTO.getSubmitUserCode())
                .between(ObjectUtil.isNotEmpty(paramDTO.getSubmitTimeStart()), WorkflowInstancePO::getBeginTime, paramDTO.getSubmitTimeStart(), paramDTO.getSubmitTimeEnd())
                .eq(WorkflowInstancePO::getIsDeleted, false);
        return list(queryWrapper);
    }

    @Override
    public List<WorkflowInstancePO> getAllInstanceList(WorkflowApprovalListParamDTO paramDTO) {
        QueryWrapper<WorkflowInstancePO> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda()
                .in(ObjectUtil.isNotEmpty(paramDTO.getBusinessTypeList()), WorkflowInstancePO::getBusinessType, paramDTO.getBusinessTypeList())
                .eq(ObjectUtil.isNotEmpty(paramDTO.getWorkflowInstanceCode()), WorkflowInstancePO::getWorkflowInstanceCode, paramDTO.getWorkflowInstanceCode())
                .eq(ObjectUtil.isNotEmpty(paramDTO.getSubmitUserCode()), WorkflowInstancePO::getSubmitUserCode, paramDTO.getSubmitUserCode())
                .between(ObjectUtil.isNotEmpty(paramDTO.getSubmitTimeStart()), WorkflowInstancePO::getBeginTime, paramDTO.getSubmitTimeStart(), paramDTO.getSubmitTimeEnd())
                .eq(WorkflowInstancePO::getIsDeleted, false)
                .orderByDesc(WorkflowInstancePO::getId);
        return list(queryWrapper);
    }

    @Override
    public long countActiveByWorkflowCode(String workflowCode) {
        QueryWrapper<WorkflowInstancePO> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda()
                .eq(WorkflowInstancePO::getWorkflowCode, workflowCode)
                .in(WorkflowInstancePO::getStatus,
                        WorkflowStatusEnum.SUBMITTED.getCode(),
                        WorkflowStatusEnum.APPROVING.getCode())
                .eq(WorkflowInstancePO::getIsDeleted, false);
        return baseMapper.selectCount(queryWrapper);
    }

    @Override
    public IPage<WorkflowInstancePO> getApprovingPageList(WorkflowApprovalListParamDTO paramDTO) {
        QueryWrapper<WorkflowInstancePO> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda()
                .eq(WorkflowInstancePO::getIsDeleted, false)
                .eq(WorkflowInstancePO::getStatus, WorkflowStatusEnum.APPROVING.getCode())
                .eq(ObjectUtil.isNotEmpty(paramDTO.getWorkflowInstanceCode()), WorkflowInstancePO::getWorkflowInstanceCode, paramDTO.getWorkflowInstanceCode())
                .eq(ObjectUtil.isNotEmpty(paramDTO.getSubmitUserCode()), WorkflowInstancePO::getSubmitUserCode, paramDTO.getSubmitUserCode())
                .between(ObjectUtil.isNotEmpty(paramDTO.getSubmitTimeStart()), WorkflowInstancePO::getBeginTime, paramDTO.getSubmitTimeStart(), paramDTO.getSubmitTimeEnd())
                .in(ObjectUtil.isNotEmpty(paramDTO.getBusinessTypeList()), WorkflowInstancePO::getBusinessType, paramDTO.getBusinessTypeList())
                .orderByDesc(WorkflowInstancePO::getId);
        return this.page(new Page<>(paramDTO.getPageNo(), paramDTO.getPageSize()), queryWrapper);
    }
}
