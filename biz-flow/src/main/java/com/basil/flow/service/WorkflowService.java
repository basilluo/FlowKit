package com.basil.flow.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.basil.flow.model.po.WorkflowPO;

import java.util.List;

/**
 * <p>
 * 审批流程定义表 服务类
 * </p>
 *
 * @author
 * @since 2026-04-27
 */
public interface WorkflowService extends IService<WorkflowPO> {

    List<WorkflowPO> getWorkflowList(List<String> workflowCodes);

    WorkflowPO getByWorkflowCode(String workflowCode);

    WorkflowPO getDefaultWorkflow();

    /**
     * 根据流程名称查询
     */
    WorkflowPO getByName(String workflowName);

    /**
     * 根据流程名称查询（排除指定编码）
     */
    WorkflowPO getByNameExcludingCode(String workflowName, String excludeCode);

    /**
     * 取消现有默认流程
     */
    void clearDefaultWorkflow();

    /**
     * 分页查询流程模板列表
     */
    IPage<WorkflowPO> pageList(String workflowName, Integer status, Integer pageNo, Integer pageSize);

    List<WorkflowPO> getByWorkflowCodeList(List<String> updateWorkflowCodes);
}
