package com.basil.flow.core;

import com.basil.flow.model.WorkflowNodeDTO;
import com.basil.flow.model.po.EmsWorkflowInstancePO;
import com.basil.flow.model.po.EmsWorkflowPO;

/**
 * @Author luole
 * description:工作流引擎接口（序列号驱动或图结构驱动）
 */
public interface WorkflowEngine {
    /**
     * 创建工作流
     *
     * @param workflowPO       工作流定义po
     * @param businessCode     业务编码
     * @param businessType     业务类型
     * @param businessSnapshot 业务快照
     * @return 审批流程实例编码
     */
    String createWorkflowInstance(EmsWorkflowPO workflowPO, String associationCode, String submitter, String businessCode, String businessType, String businessSnapshot);

    /**
     * 开始审批流程
     *
     * @param workflowInstanceCode 工作流实例编码
     * @return 是否成功
     */
    void startWorkflow(String workflowInstanceCode);

    /**
     * 审批通过
     *
     * @param workflowInstanceCode 工作流实例编码
     * @param recipientCode        审批处理编码
     * @param approvalUserCode     审批人编码
     * @param approvalUserName     审批人姓名
     * @param remark               审批意见
     * @return 是否成功
     */
    void approveWorkflow(String workflowInstanceCode, String recipientCode, String approvalUserCode, String approvalUserName, String remark);

    /**
     * 审批驳回
     *
     * @param workflowInstanceCode 工作流实例编码
     * @param recipientCode        审批处理编码
     * @param approvalUserCode     审批人编码
     * @param approvalUserName     审批人姓名
     * @param remark               驳回意见
     * @return 是否成功
     */
    void rejectWorkflow(String workflowInstanceCode, String recipientCode, String approvalUserCode, String approvalUserName, String remark);

    /**
     * 转交审批
     *
     * @param workflowInstanceCode 工作流实例编码
     * @param recipientCode        审批处理编码
     * @param fromUserCode         原审批人编码
     * @param fromUserName         原审批人姓名
     * @param toUserCode           新审批人编码
     * @param toUserName           新审批人姓名
     * @param remark               转交说明
     * @return 是否成功
     */
    void transferWorkflow(String workflowInstanceCode, String recipientCode, String fromUserCode, String fromUserName,
                          String toUserCode, String toUserName, String remark);

    /**
     * 加签操作
     *
     * @param workflowInstanceCode 工作流实例编码
     * @param recipientCode        审批处理编码
     * @param operatorUserCode     操作人编码
     * @param operatorUserName     操作人姓名
     * @param addedUserCode        加签人编码
     * @param addedUserName        加签人姓名
     * @param addedOrder           加签顺序（before：之前，after：之后，parallel：并行）
     * @param remark               加签说明
     * @return 是否成功
     */
    void addSignWorkflow(String workflowInstanceCode, String recipientCode, String operatorUserCode, String operatorUserName,
                         String addedUserCode, String addedUserName, String addedOrder, String remark);

    /**
     * 撤销工作流
     *
     * @param workflowInstanceCode 工作流实例编码
     * @param operatorUserCode     操作人编码
     * @param remark               撤销原因
     * @return 是否成功
     */
    void cancelWorkflow(String workflowInstanceCode, String operatorUserCode, String remark);
    /**
     * 工作流节点退回到指定节点
     * @param workflowInstanceCode 工作流实例编码
     * @param currentNodeCode      当前节点编码
     * @param targetNodeCode       目标节点编码
     */
    void retreatWorkflow(String workflowInstanceCode, String currentNodeCode, String targetNodeCode);

    /**
     * 获取工作流实例下一个节点
     *
     * @param instancePO       工作流实例
     * @param workflowNodeCode 当前节点code
     * @return 下一个节点信息
     */
    WorkflowNodeDTO getInstanceNextNode(EmsWorkflowInstancePO instancePO, String workflowNodeCode);
    /**
     * 获取工作流实例结束节点
     *
     * @param instancePO 工作流实例
     * @return 结束节点信息
     */
    WorkflowNodeDTO getInstanceEndNode(EmsWorkflowInstancePO instancePO);
    /**
     * 获取工作流实例下一个节点
     *
     * @param instancePO 工作流实例
     * @return 当前节点信息
     */
    WorkflowNodeDTO getInstanceCurrentNode(EmsWorkflowInstancePO instancePO);

    /**
     * 获取工作流实例第一个节点
     *
     * @param instancePO 工作流实例
     * @return 第一个节点信息
     */
    WorkflowNodeDTO getInstanceFirstNode(EmsWorkflowInstancePO instancePO);
}
