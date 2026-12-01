package com.basil.flow.common.enums;

import com.basil.flow.common.redis.SeqBaseEnum;

/**
 * @author dahei
 * @date 2022/9/15 14:16
 */
public enum SequenceEnum implements SeqBaseEnum {

    //工作流实例编码前缀
    WORKFLOW_INSTANCE(7, "WFI", "emsWorkflowInstanceCode"),
    //工作流实例节点审批事项编码前缀
    WORKFLOW_INSTANCE_NODE_RECIPIENT_CODE(7, "WFR", "emsWorkflowInstanceNodeRecipientCode"),
    WORKFLOW_INSTANCE_NODE_HIERARCHY(7, "WFH", "emsWorkflowInstanceNodeHierarchy"),
    WORKFLOW_PUSH_OA_TASK(9, "WFT", "emsWorkflowPushOaTask"),

    //工作流模板编码前缀
    WORKFLOW_CODE(7, "WF", "emsWorkflowCode"),
    //工作流模板节点编码前缀
    WORKFLOW_NODE_CODE(9, "WFN", "emsWorkflowNodeCode"),
    //工作流分配规则编码前缀
    WORKFLOW_DISTRIBUTE_CODE(9, "WFD", "emsWorkflowDistributeCode"),
    //工作流节点接收者规则编码前缀
    WORKFLOW_NODE_RECIPIENT_CODE(9, "WNR", "emsWorkflowNodeRecipientCode"),
    WORKFLOW_CONDITION_GROUP_CODE(9, "WCG", "emsWorkflowConditionGroupCode"),
    WORKFLOW_BRANCH_NODE_RECIPIENT_CODE(9, "WBNR", "emsWorkflowBranchNodeRecipientCode");
    /**
     * 序列前缀
     */
    private String prefix;
    /**
     * 业务模块
     */
    private String businessModule;

    private Integer length;

    SequenceEnum(String prefix, String businessModule) {
        this.prefix = prefix;
        this.businessModule = businessModule;
    }

    SequenceEnum(Integer length, String prefix, String businessModule) {
        this.length = length;
        this.prefix = prefix;
        this.businessModule = businessModule;
    }

    @Override
    public String getPrefix() {
        return prefix;
    }

    @Override
    public String getBusinessModule() {
        return businessModule;
    }

    /**
     * 非必须：选择实现方式，默认leaf_segment，支持redis
     *
     * @return
     */
    @Override
    public String getImpl() {
        return null;
    }

    /**
     * 非必须：含前缀的总长度，默认20
     *
     * @return
     */
    @Override
    public Integer getLength() {
        return length;
    }
}
