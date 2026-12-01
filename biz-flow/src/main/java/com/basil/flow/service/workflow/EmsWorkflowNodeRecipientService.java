package com.basil.flow.service.workflow;

import com.baomidou.mybatisplus.extension.service.IService;
import com.basil.flow.model.po.EmsWorkflowNodeRecipientPO;

import java.util.List;

/**
 * <p>
 * 审批流程节点接收者表 服务类
 * </p>
 *
 * @author
 * @since 2026-04-27
 */
public interface EmsWorkflowNodeRecipientService extends IService<EmsWorkflowNodeRecipientPO> {

    List<EmsWorkflowNodeRecipientPO> getByWorkflowNodeList(List<String> nodeCodeList);

    /**
     * 根据单个节点编码查询接收者规则
     */
    List<EmsWorkflowNodeRecipientPO> getByWorkflowNodeCode(String workflowNodeCode);

    /**
     * 根据节点编码列表批量软删除
     */
    void softDeleteByWorkflowNodeCodes(List<String> workflowNodeCodes);

    /**
     * 根据单个节点编码软删除其所有接收者规则
     */
    void softDeleteByWorkflowNodeCode(String workflowNodeCode);
}
