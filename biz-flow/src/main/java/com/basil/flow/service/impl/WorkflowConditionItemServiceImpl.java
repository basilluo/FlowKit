package com.basil.flow.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.basil.flow.mapper.WorkflowConditionItemMapper;
import com.basil.flow.model.po.WorkflowConditionItemPO;
import com.basil.flow.service.WorkflowConditionItemService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * <p>
 * 工作流条件项表 服务实现类
 * </p>
 *
 * @author
 * @since 2026-11-18
 */
@Service
public class WorkflowConditionItemServiceImpl extends ServiceImpl<WorkflowConditionItemMapper, WorkflowConditionItemPO> implements WorkflowConditionItemService {

    @Override
    public List<WorkflowConditionItemPO> getEnabledItemsByGroupCode(String groupCode) {
        return list(new LambdaQueryWrapper<WorkflowConditionItemPO>()
                .eq(WorkflowConditionItemPO::getGroupCode, groupCode)
                .eq(WorkflowConditionItemPO::getEnabled, true)
                .orderByAsc(WorkflowConditionItemPO::getSortOrder));
    }

    @Override
    public List<WorkflowConditionItemPO> getItemsByGroupCode(String groupCode) {
        return list(new LambdaQueryWrapper<WorkflowConditionItemPO>()
                .eq(WorkflowConditionItemPO::getGroupCode, groupCode)
                .orderByAsc(WorkflowConditionItemPO::getSortOrder));
    }

    @Override
    public WorkflowConditionItemPO getByItemCode(String conditionItemCode) {
        return getById(conditionItemCode);
    }
}
