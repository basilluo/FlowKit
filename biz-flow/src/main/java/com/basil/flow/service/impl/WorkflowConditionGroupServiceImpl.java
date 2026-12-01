package com.basil.flow.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.basil.flow.common.enums.ConditionLogicTypeEnum;
import com.basil.flow.mapper.WorkflowConditionGroupMapper;
import com.basil.flow.model.po.WorkflowConditionGroupPO;
import com.basil.flow.service.WorkflowConditionGroupService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * <p>
 * 工作流条件组表（支持嵌套） 服务实现类
 * </p>
 *
 * @author
 * @since 2026-11-18
 */
@Service
public class WorkflowConditionGroupServiceImpl extends ServiceImpl<WorkflowConditionGroupMapper, WorkflowConditionGroupPO> implements WorkflowConditionGroupService {

    @Override
    public List<WorkflowConditionGroupPO> getTopGroupsByNodeCode(String nodeCode) {
        return list(new LambdaQueryWrapper<WorkflowConditionGroupPO>()
                .eq(WorkflowConditionGroupPO::getNodeCode, nodeCode)
                .isNull(WorkflowConditionGroupPO::getParentGroupCode)
                .eq(WorkflowConditionGroupPO::getEnabled, true)
                .orderByAsc(WorkflowConditionGroupPO::getSortOrder));
    }

    @Override
    public List<WorkflowConditionGroupPO> getTopGroupsByTransitionId(Long transitionId) {
        return list(new LambdaQueryWrapper<WorkflowConditionGroupPO>()
                .eq(WorkflowConditionGroupPO::getTransitionId, transitionId)
                .isNull(WorkflowConditionGroupPO::getParentGroupCode)
                .eq(WorkflowConditionGroupPO::getEnabled, true)
                .orderByAsc(WorkflowConditionGroupPO::getSortOrder));
    }

    @Override
    public List<WorkflowConditionGroupPO> getChildGroupsByParentCode(String parentGroupCode) {
        return list(new LambdaQueryWrapper<WorkflowConditionGroupPO>()
                .eq(WorkflowConditionGroupPO::getParentGroupCode, parentGroupCode)
                .eq(WorkflowConditionGroupPO::getEnabled, true)
                .orderByAsc(WorkflowConditionGroupPO::getSortOrder));
    }

    @Override
    public List<WorkflowConditionGroupPO> getGroupsByWorkflowCode(String workflowCode) {
        return list(new LambdaQueryWrapper<WorkflowConditionGroupPO>()
                .eq(WorkflowConditionGroupPO::getWorkflowCode, workflowCode)
                .eq(WorkflowConditionGroupPO::getEnabled, true)
                .orderByAsc(WorkflowConditionGroupPO::getSortOrder));
    }

    @Override
    public WorkflowConditionGroupPO getByGroupCode(String groupCode) {
        QueryWrapper<WorkflowConditionGroupPO> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(WorkflowConditionGroupPO::getGroupCode, groupCode)
                .eq(WorkflowConditionGroupPO::getEnabled, true);
        return getOne(queryWrapper);
    }

    @Override
    public WorkflowConditionGroupPO getOrCreateImplicitGroup(String workflowCode, String nodeCode, Long transitionId) {
        // 先查找是否存在隐式组
        LambdaQueryWrapper<WorkflowConditionGroupPO> wrapper = new LambdaQueryWrapper<WorkflowConditionGroupPO>()
                .eq(WorkflowConditionGroupPO::getWorkflowCode, workflowCode)
                .eq(WorkflowConditionGroupPO::getIsImplicit, true);

        if (nodeCode != null) {
            wrapper.eq(WorkflowConditionGroupPO::getNodeCode, nodeCode);
        } else {
            wrapper.isNull(WorkflowConditionGroupPO::getNodeCode);
        }

        if (transitionId != null) {
            wrapper.eq(WorkflowConditionGroupPO::getTransitionId, transitionId);
        } else {
            wrapper.isNull(WorkflowConditionGroupPO::getTransitionId);
        }

        WorkflowConditionGroupPO implicitGroup = getOne(wrapper);
        if (implicitGroup != null) {
            return implicitGroup;
        }

        // 不存在则创建
        implicitGroup = new WorkflowConditionGroupPO();
        implicitGroup.setWorkflowCode(workflowCode);
        implicitGroup.setNodeCode(nodeCode);
        implicitGroup.setTransitionId(transitionId);
        implicitGroup.setLogicType(ConditionLogicTypeEnum.AND.getCode());
        implicitGroup.setGroupName("隐式条件组");
        implicitGroup.setIsImplicit(true);
        implicitGroup.setEnabled(true);
        implicitGroup.setSortOrder(0);

        save(implicitGroup);
        return implicitGroup;
    }

    @Override
    public List<WorkflowConditionGroupPO> getTopGroupsByNodeCodeList(List<String> nodeCodeList) {
        QueryWrapper<WorkflowConditionGroupPO> queryWrapper = new QueryWrapper<WorkflowConditionGroupPO>();
        queryWrapper.lambda().in(WorkflowConditionGroupPO::getNodeCode, nodeCodeList)
                .isNull(WorkflowConditionGroupPO::getParentGroupCode)
                .eq(WorkflowConditionGroupPO::getEnabled, true)
                .orderByAsc(WorkflowConditionGroupPO::getSortOrder);
        return list(queryWrapper);
    }
}
