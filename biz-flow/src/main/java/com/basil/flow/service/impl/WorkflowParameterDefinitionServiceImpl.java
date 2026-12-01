package com.basil.flow.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.basil.flow.mapper.WorkflowParameterDefinitionMapper;
import com.basil.flow.model.po.WorkflowParameterDefinitionPO;
import com.basil.flow.service.WorkflowParameterDefinitionService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * <p>
 * 工作流参数定义表 服务实现类
 * </p>
 *
 * @author
 * @since 2026-11-18
 */
@Service
public class WorkflowParameterDefinitionServiceImpl extends ServiceImpl<WorkflowParameterDefinitionMapper, WorkflowParameterDefinitionPO> implements WorkflowParameterDefinitionService {

    @Override
    public WorkflowParameterDefinitionPO getByParamCode(String paramCode) {
        return getOne(new LambdaQueryWrapper<WorkflowParameterDefinitionPO>()
                .eq(WorkflowParameterDefinitionPO::getParamCode, paramCode));
    }

    @Override
    public List<WorkflowParameterDefinitionPO> getEnabledParameters() {
        return list(new LambdaQueryWrapper<WorkflowParameterDefinitionPO>()
                .eq(WorkflowParameterDefinitionPO::getEnabled, true));
    }

    @Override
    public boolean existsByParamCode(String paramCode) {
        return count(new LambdaQueryWrapper<WorkflowParameterDefinitionPO>()
                .eq(WorkflowParameterDefinitionPO::getParamCode, paramCode)) > 0;
    }

    @Override
    public List<WorkflowParameterDefinitionPO> getEnabledByBusinessType(String businessType) {
        return list(new LambdaQueryWrapper<WorkflowParameterDefinitionPO>()
                .eq(WorkflowParameterDefinitionPO::getBusinessType, businessType)
                .eq(WorkflowParameterDefinitionPO::getEnabled, true));
    }

    @Override
    public List<String> getParamCodesByBusinessType(String businessType) {
        return getEnabledByBusinessType(businessType).stream()
                .map(WorkflowParameterDefinitionPO::getParamCode)
                .collect(Collectors.toList());
    }
}
