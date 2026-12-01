package com.basil.flow.service.workflow;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.basil.flow.model.po.EmsWorkflowPO;

import java.util.List;

/**
 * <p>
 * 审批流程定义表 服务类
 * </p>
 *
 * @author
 * @since 2026-04-27
 */
public interface EmsWorkflowService extends IService<EmsWorkflowPO> {

    List<EmsWorkflowPO> getWorkflowList(List<String> workflowCodes);

    EmsWorkflowPO getByWorkflowCode(String workflowCode);

    EmsWorkflowPO getDefaultWorkflow();

    /**
     * 根据流程名称查询
     */
    EmsWorkflowPO getByName(String workflowName);

    /**
     * 根据流程名称查询（排除指定编码）
     */
    EmsWorkflowPO getByNameExcludingCode(String workflowName, String excludeCode);

    /**
     * 取消现有默认流程
     */
    void clearDefaultWorkflow();

    /**
     * 分页查询流程模板列表
     */
    IPage<EmsWorkflowPO> pageList(String workflowName, Integer status, List<String> workflowCodes, Integer pageNo, Integer pageSize);

    List<EmsWorkflowPO> getByWorkflowCodeList(List<String> updateWorkflowCodes);
}
