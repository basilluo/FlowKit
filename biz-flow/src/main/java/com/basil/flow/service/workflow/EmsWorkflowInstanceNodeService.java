package com.basil.flow.service.workflow;

import com.baomidou.mybatisplus.extension.service.IService;
import com.basil.flow.common.enums.WorkflowStatusEnum;
import com.basil.flow.model.po.EmsWorkflowInstanceNodePO;

import java.util.Date;
import java.util.List;

/**
 * <p>
 * 审批流实例节点表(节点级别) 服务类
 * </p>
 *
 * @author
 * @since 2026-05-08
 */
public interface EmsWorkflowInstanceNodeService extends IService<EmsWorkflowInstanceNodePO> {

    void updateStatus(String workflowInstanceCode, String workflowNodeCode, WorkflowStatusEnum statusEnum, Date arriveTime, Date dealTime);

    void updateNotDealtNodeToExpired(String workflowInstanceCode, List<String> nodeCodeList, WorkflowStatusEnum invalid);

    List<EmsWorkflowInstanceNodePO> getByInstanceCodeList(List<String> workflowInstanceCodeList);

    List<EmsWorkflowInstanceNodePO> getByInstanceCode(String workflowInstanceCode);

    List<EmsWorkflowInstanceNodePO> getApprovingByInstanceCodeList(List<String> instanceCodes);
}
