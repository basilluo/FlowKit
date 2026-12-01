package com.basil.flow.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.basil.flow.model.po.WorkflowNodeBranchPO;
import com.basil.flow.mapper.WorkflowNodeBranchMapper;
import com.basil.flow.service.WorkflowNodeBranchService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;

/**
 * <p>
 * 流程分支表 服务实现类
 * </p>
 *
 * @author
 * @since 2026-11-25
 */
@Service
public class WorkflowNodeBranchServiceImpl extends ServiceImpl<WorkflowNodeBranchMapper, WorkflowNodeBranchPO> implements WorkflowNodeBranchService {

    @Override
    public List<WorkflowNodeBranchPO> getByWorkflowNodeCode(String workflowNodeCode) {
        if (workflowNodeCode == null || workflowNodeCode.isEmpty()) {
            return Collections.emptyList();
        }
        return list(new LambdaQueryWrapper<WorkflowNodeBranchPO>()
                .eq(WorkflowNodeBranchPO::getWorkflowNodeCode, workflowNodeCode)
                .eq(WorkflowNodeBranchPO::getEnabled, true)
                .orderByAsc(WorkflowNodeBranchPO::getSortOrder));
    }

    @Override
    public List<WorkflowNodeBranchPO> getByWorkflowCode(String workflowCode) {
        if (workflowCode == null || workflowCode.isEmpty()) {
            return Collections.emptyList();
        }
        return list(new LambdaQueryWrapper<WorkflowNodeBranchPO>()
                .eq(WorkflowNodeBranchPO::getWorkflowCode, workflowCode)
                .eq(WorkflowNodeBranchPO::getEnabled, true)
                .orderByAsc(WorkflowNodeBranchPO::getSortOrder));
    }

    @Override
    public List<WorkflowNodeBranchPO> getByWorkflowNodeCodes(List<String> workflowNodeCodes) {
        if (workflowNodeCodes == null || workflowNodeCodes.isEmpty()) {
            return Collections.emptyList();
        }
        return list(new LambdaQueryWrapper<WorkflowNodeBranchPO>()
                .in(WorkflowNodeBranchPO::getWorkflowNodeCode, workflowNodeCodes)
                .eq(WorkflowNodeBranchPO::getEnabled, true)
                .orderByAsc(WorkflowNodeBranchPO::getSortOrder));
    }
}
