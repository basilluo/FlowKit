package com.basil.flow.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.basil.flow.common.enums.WorkflowStatusEnum;
import com.basil.flow.model.po.WorkflowInstanceNodePO;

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
public interface WorkflowInstanceNodeService extends IService<WorkflowInstanceNodePO> {

    void updateStatus(String workflowInstanceCode, String workflowNodeCode, WorkflowStatusEnum statusEnum, Date arriveTime, Date dealTime);

    void updateNotDealtNodeToExpired(String workflowInstanceCode, List<String> nodeCodeList, WorkflowStatusEnum invalid);

    List<WorkflowInstanceNodePO> getByInstanceCodeList(List<String> workflowInstanceCodeList);

    List<WorkflowInstanceNodePO> getByInstanceCode(String workflowInstanceCode);

    List<WorkflowInstanceNodePO> getApprovingByInstanceCodeList(List<String> instanceCodes);
}
