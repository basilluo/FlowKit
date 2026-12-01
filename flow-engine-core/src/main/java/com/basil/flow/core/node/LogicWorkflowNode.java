package com.basil.flow.core.node;

import com.basil.flow.common.enums.WorkflowNodeTypeEnum;
import com.basil.flow.model.WorkflowNodeDTO;
import com.basil.flow.model.po.EmsWorkflowInstancePO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 条件分支逻辑节点的运行时策略（防御性代码）
 *
 * 在 GraphWorkflowEngine 中，LOGIC 节点已在 createWorkflowInstance 时
 * 通过 GraphPathResolver 预解析完毕，运行时路径中不应再出现 LOGIC 节点。
 *
 * 此策略作为防御性代码，当意外遇到 LOGIC 节点时：
 * 1. 记录警告日志
 * 2. 直接跳转到下一节点（按 serialNum）
 *
 * 注意：如果需要支持运行时动态分支评估，应修改 GraphWorkflowEngine
 * 使其不预解析路径，而是在运行时通过此节点评估分支条件。
 */
@Slf4j
@Component
public class LogicWorkflowNode extends AbstractWorkflowNodeStrategy {

    @Override
    public void doExecute(EmsWorkflowInstancePO instancePO, WorkflowNodeDTO node) {
        log.warn("运行时遇到意外的条件分支逻辑节点(应在创建实例时已穿透): " +
                        "workflowInstanceCode={}, nodeCode={}, nodeName={}",
                instancePO.getWorkflowInstanceCode(),
                node.getWorkflowNodeCode(),
                node.getWorkflowNodeName());

        // 直接跳转到下一节点
        jumpNextNode(instancePO, node);
    }

    @Override
    public void afterPropertiesSet() throws Exception {
        put(WorkflowNodeTypeEnum.LOGIC.getCode(), this);
    }
}
