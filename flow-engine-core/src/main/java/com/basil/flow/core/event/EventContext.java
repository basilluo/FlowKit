package com.basil.flow.core.event;

import com.basil.flow.model.po.WorkflowInstancePO;
import com.basil.flow.model.WorkflowNodeDTO;
import lombok.Data;

/**
 * 事件执行上下文 — 封装流程运行时信息，供事件处理器使用
 *
 * @author luole
 */
@Data
public class EventContext {

    /**
     * 流程编码
     */
    private String workflowCode;

    /**
     * 流程实例编码
     */
    private String workflowInstanceCode;

    /**
     * 当前节点编码
     */
    private String workflowNodeCode;

    /**
     * 当前节点名称
     */
    private String workflowNodeName;

    /**
     * 当前节点类型
     */
    private Integer nodeType;

    /**
     * 提交人编码
     */
    private String submitUserCode;

    /**
     * 业务编码
     */
    private String businessCode;

    /**
     * 业务类型
     */
    private String businessType;

    /**
     * 业务快照 JSON
     */
    private String businessSnapshot;

    /**
     * 从流程实例PO和节点DTO构建上下文
     */
    public static EventContext of(WorkflowInstancePO instancePO, WorkflowNodeDTO node) {
        EventContext ctx = new EventContext();
        ctx.setWorkflowCode(instancePO.getWorkflowCode());
        ctx.setWorkflowInstanceCode(instancePO.getWorkflowInstanceCode());
        ctx.setWorkflowNodeCode(node.getWorkflowNodeCode());
        ctx.setWorkflowNodeName(node.getWorkflowNodeName());
        ctx.setNodeType(node.getNodeType());
        ctx.setSubmitUserCode(instancePO.getSubmitUserCode());
        ctx.setBusinessCode(instancePO.getBusinessCode());
        ctx.setBusinessType(instancePO.getBusinessType());
        ctx.setBusinessSnapshot(instancePO.getBusinessSnapshot());
        return ctx;
    }
}
