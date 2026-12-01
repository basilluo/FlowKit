package com.basil.flow.service.workflow;

import com.baomidou.mybatisplus.extension.service.IService;
import com.basil.flow.model.po.EmsWorkflowInstanceNodeHierarchyPO;

import java.util.List;

/**
 * <p>
 * 审批流程实例节点审批层次表 服务类
 * </p>
 *
 * @author
 * @since 2026-04-27
 */
public interface EmsWorkflowInstanceNodeHierarchyService extends IService<EmsWorkflowInstanceNodeHierarchyPO> {

    List<EmsWorkflowInstanceNodeHierarchyPO> getByNodeCode(String workflowInstanceCode, String workflowNodeCode);

    void setNodeHasPosted(String workflowInstanceCode, String workflowNodeCode);

    List<EmsWorkflowInstanceNodeHierarchyPO> getByInstanceCodeList(List<String> workflowInstanceCodeList);

    List<EmsWorkflowInstanceNodeHierarchyPO> getByInstanceCode(String workflowInstanceCode);

    EmsWorkflowInstanceNodeHierarchyPO getByInstanceAndHierarchyCode(String workflowInstanceCode, String hierarchyCode);
}
