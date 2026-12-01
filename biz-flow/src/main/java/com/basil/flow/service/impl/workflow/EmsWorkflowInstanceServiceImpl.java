package com.basil.flow.service.impl.workflow;

import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.basil.flow.common.enums.WorkflowStatusEnum;
import com.basil.flow.mapper.workflow.EmsWorkflowInstanceMapper;
import com.basil.flow.model.dto.WorkflowApprovalListParamDTO;
import com.basil.flow.model.po.EmsWorkflowInstancePO;
import com.basil.flow.service.workflow.EmsWorkflowInstanceService;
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
public class EmsWorkflowInstanceServiceImpl extends ServiceImpl<EmsWorkflowInstanceMapper, EmsWorkflowInstancePO> implements EmsWorkflowInstanceService {

    @Override
    public EmsWorkflowInstancePO getByInstanceCode(String workflowInstanceCode) {
        QueryWrapper<EmsWorkflowInstancePO> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(EmsWorkflowInstancePO::getWorkflowInstanceCode, workflowInstanceCode)
                .eq(EmsWorkflowInstancePO::getIsDeleted, false);
        return baseMapper.selectOne(queryWrapper);
    }

    @Override
    public void endWorkflowInstance(String workflowInstanceCode, Integer status, String remark) {
        UpdateWrapper<EmsWorkflowInstancePO> updateWrapper = new UpdateWrapper<>();
        updateWrapper.lambda().eq(EmsWorkflowInstancePO::getWorkflowInstanceCode, workflowInstanceCode)
                .eq(EmsWorkflowInstancePO::getIsDeleted, false)
                .set(EmsWorkflowInstancePO::getDescription, remark)
                .set(EmsWorkflowInstancePO::getStatus, status)
                .set(EmsWorkflowInstancePO::getEndTime, new java.util.Date());
        baseMapper.update(null, updateWrapper);
    }

    @Override
    public List<EmsWorkflowInstancePO> getWorkflowInstanceCodeList(List<String> instanceCodes) {
        QueryWrapper<EmsWorkflowInstancePO> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda()
                .in(EmsWorkflowInstancePO::getWorkflowInstanceCode, instanceCodes)
                .eq(EmsWorkflowInstancePO::getIsDeleted, false);
        return list(queryWrapper);
    }

    @Override
    public EmsWorkflowInstancePO getByInstanceBusinessCode(String workflowInstanceCode) {
        QueryWrapper<EmsWorkflowInstancePO> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(EmsWorkflowInstancePO::getWorkflowInstanceCode, workflowInstanceCode)
                .eq(EmsWorkflowInstancePO::getIsDeleted, false);
        return baseMapper.selectOne(queryWrapper);
    }

    @Override
    public IPage<EmsWorkflowInstancePO> getListBySubmitUser(WorkflowApprovalListParamDTO paramDTO) {
        QueryWrapper<EmsWorkflowInstancePO> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(EmsWorkflowInstancePO::getSubmitUserCode, paramDTO.getSubmitUserCode())
                .eq(EmsWorkflowInstancePO::getAssociationCode, paramDTO.getOrganizationCode())
                .eq(EmsWorkflowInstancePO::getIsDeleted, false)
                .eq(ObjectUtil.isNotEmpty(paramDTO.getWorkflowInstanceCode()), EmsWorkflowInstancePO::getWorkflowInstanceCode, paramDTO.getWorkflowInstanceCode())
                .between(ObjectUtil.isNotEmpty(paramDTO.getSubmitTimeStart()), EmsWorkflowInstancePO::getBeginTime, paramDTO.getSubmitTimeStart(), paramDTO.getSubmitTimeEnd())
                .in(ObjectUtil.isNotEmpty(paramDTO.getBusinessTypeList()), EmsWorkflowInstancePO::getBusinessType, paramDTO.getBusinessTypeList())
                .orderByDesc(EmsWorkflowInstancePO::getId);
        return this.page(new Page<>(paramDTO.getPageNo(), paramDTO.getPageSize()), queryWrapper);
    }

    @Override
    public List<EmsWorkflowInstancePO> getByBusinessCodeListAndType(List<String> businessTypeList, List<String> businessCodeList) {
        if (!ObjectUtil.isAllNotEmpty(businessCodeList, businessTypeList)) {
            return new ArrayList<>();
        }
        QueryWrapper<EmsWorkflowInstancePO> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda()
                .in(EmsWorkflowInstancePO::getBusinessType, businessTypeList)
                .in(EmsWorkflowInstancePO::getBusinessCode, businessCodeList)
                .eq(EmsWorkflowInstancePO::getIsDeleted, false)
                .orderByDesc(EmsWorkflowInstancePO::getId);
        return list(queryWrapper);
    }

    @Override
    public List<EmsWorkflowInstancePO> listByBusinessCode(String businessCode) {
        QueryWrapper<EmsWorkflowInstancePO> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda()
                .eq(EmsWorkflowInstancePO::getBusinessCode, businessCode)
                .eq(EmsWorkflowInstancePO::getIsDeleted, false);
        return baseMapper.selectList(queryWrapper);
    }

    @Override
    public List<EmsWorkflowInstancePO> getApprovingList(WorkflowApprovalListParamDTO paramDTO) {
        QueryWrapper<EmsWorkflowInstancePO> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda()
                .in(ObjectUtil.isNotEmpty(paramDTO.getBusinessTypeList()), EmsWorkflowInstancePO::getBusinessType, paramDTO.getBusinessTypeList())
                .eq(EmsWorkflowInstancePO::getAssociationCode, paramDTO.getOrganizationCode())
                .eq(EmsWorkflowInstancePO::getStatus, WorkflowStatusEnum.APPROVING.getCode())
                .eq(ObjectUtil.isNotEmpty(paramDTO.getWorkflowInstanceCode()), EmsWorkflowInstancePO::getWorkflowInstanceCode, paramDTO.getWorkflowInstanceCode())
                .eq(ObjectUtil.isNotEmpty(paramDTO.getSubmitUserCode()), EmsWorkflowInstancePO::getSubmitUserCode, paramDTO.getSubmitUserCode())
                .between(ObjectUtil.isNotEmpty(paramDTO.getSubmitTimeStart()), EmsWorkflowInstancePO::getBeginTime, paramDTO.getSubmitTimeStart(), paramDTO.getSubmitTimeEnd())
                .eq(EmsWorkflowInstancePO::getIsDeleted, false);
        return list(queryWrapper);
    }

    @Override
    public List<EmsWorkflowInstancePO> getAllInstanceList(WorkflowApprovalListParamDTO paramDTO) {
        QueryWrapper<EmsWorkflowInstancePO> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda()
                .in(ObjectUtil.isNotEmpty(paramDTO.getBusinessTypeList()), EmsWorkflowInstancePO::getBusinessType, paramDTO.getBusinessTypeList())
                .eq(ObjectUtil.isNotEmpty(paramDTO.getWorkflowInstanceCode()), EmsWorkflowInstancePO::getWorkflowInstanceCode, paramDTO.getWorkflowInstanceCode())
                .eq(ObjectUtil.isNotEmpty(paramDTO.getSubmitUserCode()), EmsWorkflowInstancePO::getSubmitUserCode, paramDTO.getSubmitUserCode())
                .between(ObjectUtil.isNotEmpty(paramDTO.getSubmitTimeStart()), EmsWorkflowInstancePO::getBeginTime, paramDTO.getSubmitTimeStart(), paramDTO.getSubmitTimeEnd())
                .eq(EmsWorkflowInstancePO::getIsDeleted, false)
                .orderByDesc(EmsWorkflowInstancePO::getId);
        return list(queryWrapper);
    }

    @Override
    public long countActiveByWorkflowCode(String workflowCode) {
        QueryWrapper<EmsWorkflowInstancePO> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda()
                .eq(EmsWorkflowInstancePO::getWorkflowCode, workflowCode)
                .in(EmsWorkflowInstancePO::getStatus,
                        WorkflowStatusEnum.SUBMITTED.getCode(),
                        WorkflowStatusEnum.APPROVING.getCode())
                .eq(EmsWorkflowInstancePO::getIsDeleted, false);
        return baseMapper.selectCount(queryWrapper);
    }

    @Override
    public IPage<EmsWorkflowInstancePO> getApprovingPageList(WorkflowApprovalListParamDTO paramDTO) {
        QueryWrapper<EmsWorkflowInstancePO> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda()
                .eq(EmsWorkflowInstancePO::getAssociationCode, paramDTO.getOrganizationCode())
                .eq(EmsWorkflowInstancePO::getIsDeleted, false)
                .eq(EmsWorkflowInstancePO::getStatus, WorkflowStatusEnum.APPROVING.getCode())
                .eq(ObjectUtil.isNotEmpty(paramDTO.getWorkflowInstanceCode()), EmsWorkflowInstancePO::getWorkflowInstanceCode, paramDTO.getWorkflowInstanceCode())
                .eq(ObjectUtil.isNotEmpty(paramDTO.getSubmitUserCode()), EmsWorkflowInstancePO::getSubmitUserCode, paramDTO.getSubmitUserCode())
                .between(ObjectUtil.isNotEmpty(paramDTO.getSubmitTimeStart()), EmsWorkflowInstancePO::getBeginTime, paramDTO.getSubmitTimeStart(), paramDTO.getSubmitTimeEnd())
                .in(ObjectUtil.isNotEmpty(paramDTO.getBusinessTypeList()), EmsWorkflowInstancePO::getBusinessType, paramDTO.getBusinessTypeList())
                .orderByDesc(EmsWorkflowInstancePO::getId);
        return this.page(new Page<>(paramDTO.getPageNo(), paramDTO.getPageSize()), queryWrapper);
    }
}
