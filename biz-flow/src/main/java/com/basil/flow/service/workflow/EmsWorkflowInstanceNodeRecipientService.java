package com.basil.flow.service.workflow;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.basil.flow.common.enums.WorkflowStatusEnum;
import com.basil.flow.model.dto.WorkflowApprovalListParamDTO;
import com.basil.flow.model.po.EmsWorkflowInstanceNodeRecipientPO;

import java.util.List;

/**
 * <p>
 * 审批流实例节点接收人处理表 服务类
 * </p>
 *
 * @author
 * @since 2026-04-27
 */
public interface EmsWorkflowInstanceNodeRecipientService extends IService<EmsWorkflowInstanceNodeRecipientPO> {

    EmsWorkflowInstanceNodeRecipientPO getByRecipientCode(String recipientCode, String workflowInstanceCode);

    void updateRecipientDealt(String workflowInstanceCode, String recipientCode, String approvalUserCode, String approvalUserName, WorkflowStatusEnum status, String remark);

    List<EmsWorkflowInstanceNodeRecipientPO> getByInstanceAndNodeCode(String workflowInstanceCode, String workflowNodeCode);

    void updateNotDealtToExpired(String workflowInstanceCode, String workflowNodeCode, WorkflowStatusEnum invalid, String message);

    IPage<EmsWorkflowInstanceNodeRecipientPO> getToDoListByAccountCode(WorkflowApprovalListParamDTO paramDTO);

    IPage<EmsWorkflowInstanceNodeRecipientPO> getDoneListByAccountCode(String associationCode, String accountCode, Integer pageNo, Integer pageSize);

    List<EmsWorkflowInstanceNodeRecipientPO> getByInstanceCodeList(List<String> workflowInstanceCodeList);

    List<EmsWorkflowInstanceNodeRecipientPO> getByInstanceCode(String workflowInstanceCode);

    List<EmsWorkflowInstanceNodeRecipientPO> getByInstanceAndRecipientCode(String workflowInstanceCode, List<String> recipientCodeList);

    List<EmsWorkflowInstanceNodeRecipientPO> getApprovingListByInstanceAndNodeCode(String workflowInstanceCode, String workflowNodeCode);

    IPage<EmsWorkflowInstanceNodeRecipientPO> getDoneListByAccountCodeDistinct(WorkflowApprovalListParamDTO paramDTO);

    long countDoneListWithDistinct(WorkflowApprovalListParamDTO paramDTO);
    List<EmsWorkflowInstanceNodeRecipientPO> getNodeExpiredRecipientList(String workflowInstanceCode, String workflowNodeCode);

    /**
     * 更新审批节点接收人的审批人信息
     *
     * @param recipientCode        接收人编码
     * @param workflowInstanceCode 流程实例编码
     * @param newApproveUserCode   新审批人编码
     * @param newApproveUserName   新审批人姓名
     */
    void updateApprovalUser(String recipientCode, String workflowInstanceCode, String newApproveUserCode, String newApproveUserName);
}
