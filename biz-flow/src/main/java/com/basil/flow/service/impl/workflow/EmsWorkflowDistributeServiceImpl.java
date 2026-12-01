package com.basil.flow.service.impl.workflow;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.basil.flow.mapper.workflow.EmsWorkflowDistributeMapper;
import com.basil.flow.model.po.EmsWorkflowDistributePO;
import com.basil.flow.service.workflow.EmsWorkflowDistributeService;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Set;

/**
 * <p>
 * 审批模版分配表 服务实现类
 * </p>
 *
 * @author
 * @since 2026-08-05
 */
@Service
public class EmsWorkflowDistributeServiceImpl extends ServiceImpl<EmsWorkflowDistributeMapper, EmsWorkflowDistributePO> implements EmsWorkflowDistributeService {

    @Override
    public EmsWorkflowDistributePO getByBusinessTypeAndOrgCode(String businessType, String organizationCode) {
        QueryWrapper<EmsWorkflowDistributePO> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda()
                .eq(EmsWorkflowDistributePO::getBusinessType, businessType)
                .eq(EmsWorkflowDistributePO::getOrganizationCode, organizationCode)
                .eq(EmsWorkflowDistributePO::getIsEnabled, true)
                .eq(EmsWorkflowDistributePO::getIsDeleted, false);
        return getOne(queryWrapper);
    }

    @Override
    public List<EmsWorkflowDistributePO> listByDistributeCodes(Set<String> distributeCodes) {
        if (distributeCodes == null || distributeCodes.isEmpty()) {
            return new java.util.ArrayList<>();
        }
        QueryWrapper<EmsWorkflowDistributePO> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda()
                .in(EmsWorkflowDistributePO::getDistributeCode, distributeCodes)
                .eq(EmsWorkflowDistributePO::getIsDeleted, false);
        return list(queryWrapper);
    }

    @Override
    public List<EmsWorkflowDistributePO> getByWorkflowCode(String workflowCode) {
        QueryWrapper<EmsWorkflowDistributePO> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda()
                .eq(EmsWorkflowDistributePO::getWorkflowCode, workflowCode)
                .eq(EmsWorkflowDistributePO::getIsDeleted, false);
        return list(queryWrapper);
    }

    @Override
    public List<EmsWorkflowDistributePO> getByBusinessType(String businessType) {
        QueryWrapper<EmsWorkflowDistributePO> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda()
                .eq(EmsWorkflowDistributePO::getBusinessType, businessType)
                .eq(EmsWorkflowDistributePO::getIsDeleted, false);
        return list(queryWrapper);
    }

    @Override
    public void softDeleteByWorkflowCode(String workflowCode) {
        UpdateWrapper<EmsWorkflowDistributePO> updateWrapper = new UpdateWrapper<>();
        updateWrapper.lambda().set(EmsWorkflowDistributePO::getIsDeleted, true)
                .eq(EmsWorkflowDistributePO::getWorkflowCode, workflowCode)
                .eq(EmsWorkflowDistributePO::getIsDeleted, false);
        baseMapper.update(null, updateWrapper);
    }

    @Override
    public IPage<EmsWorkflowDistributePO> pageList(String workflowCode, String businessType,
                                                   String organizationCode,
                                                   int pageNo, int pageSize) {
        Page<EmsWorkflowDistributePO> page = new Page<>(pageNo, pageSize);
        QueryWrapper<EmsWorkflowDistributePO> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda()
                .eq(StrUtil.isNotBlank(workflowCode), EmsWorkflowDistributePO::getWorkflowCode, workflowCode)
                .eq(StrUtil.isNotBlank(businessType), EmsWorkflowDistributePO::getBusinessType, businessType)
                .eq(StrUtil.isNotBlank(organizationCode), EmsWorkflowDistributePO::getOrganizationCode, organizationCode)
                .eq(EmsWorkflowDistributePO::getIsDeleted, false)
                .orderByDesc(EmsWorkflowDistributePO::getGmtCreate);
        return page(page, queryWrapper);
    }

    @Override
    public List<EmsWorkflowDistributePO> getByWorkflowCodeList(Set<String> workflowCodes) {
        if (ObjectUtil.isEmpty(workflowCodes)) {
            return Collections.emptyList();
        }
        QueryWrapper<EmsWorkflowDistributePO> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda()
                .in(EmsWorkflowDistributePO::getWorkflowCode, workflowCodes)
                .eq(EmsWorkflowDistributePO::getIsDeleted, false)
                .orderByDesc(EmsWorkflowDistributePO::getId);
        return list(queryWrapper);
    }
}
