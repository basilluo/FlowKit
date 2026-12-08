package com.basil.flow.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.basil.flow.model.po.WorkflowNodeEventPO;
import com.basil.flow.mapper.WorkflowNodeEventMapper;
import com.basil.flow.service.WorkflowNodeEventService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 节点事件绑定表 服务实现类
 *
 * @author luole
 */
@Service
public class WorkflowNodeEventServiceImpl extends ServiceImpl<WorkflowNodeEventMapper, WorkflowNodeEventPO> implements WorkflowNodeEventService {

    @Override
    public List<WorkflowNodeEventPO> getByNodeCode(String nodeCode) {
        return this.list(new LambdaQueryWrapper<WorkflowNodeEventPO>()
                .eq(WorkflowNodeEventPO::getNodeCode, nodeCode)
                .eq(WorkflowNodeEventPO::getEnabled, true)
                .orderByAsc(WorkflowNodeEventPO::getExecOrder));
    }

    @Override
    public void deleteByWorkflowCode(String workflowCode) {
        this.remove(new LambdaQueryWrapper<WorkflowNodeEventPO>()
                .eq(WorkflowNodeEventPO::getWorkflowCode, workflowCode));
    }
}
