package com.basil.flow.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.basil.flow.model.po.WorkflowInstanceNodeHierarchyPO;

import java.util.List;

/**
 * <p>
 * 审批流程实例节点审批层次表 服务类
 * </p>
 *
 * @author
 * @since 2026-04-27
 */
public interface WorkflowInstanceNodeHierarchyService extends IService<WorkflowInstanceNodeHierarchyPO> {

    List<WorkflowInstanceNodeHierarchyPO> getByNodeCode(String workflowInstanceCode, String workflowNodeCode);

    void setNodeHasPosted(String workflowInstanceCode, String workflowNodeCode);

    List<WorkflowInstanceNodeHierarchyPO> getByInstanceCodeList(List<String> workflowInstanceCodeList);

    List<WorkflowInstanceNodeHierarchyPO> getByInstanceCode(String workflowInstanceCode);

    WorkflowInstanceNodeHierarchyPO getByInstanceAndHierarchyCode(String workflowInstanceCode, String hierarchyCode);
}
