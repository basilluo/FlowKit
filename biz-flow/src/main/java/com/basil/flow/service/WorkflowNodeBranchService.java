package com.basil.flow.service;

import com.basil.flow.model.po.WorkflowNodeBranchPO;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * <p>
 * 流程分支表 服务类
 * </p>
 *
 * @author
 * @since 2026-11-25
 */
public interface WorkflowNodeBranchService extends IService<WorkflowNodeBranchPO> {

    /**
     * 根据工作流节点编码获取分支列表（按 sortOrder 排序）
     *
     * @param workflowNodeCode 工作流节点编码
     * @return 分支列表
     */
    List<WorkflowNodeBranchPO> getByWorkflowNodeCode(String workflowNodeCode);

    /**
     * 根据工作流编码获取所有分支
     *
     * @param workflowCode 工作流编码
     * @return 分支列表
     */
    List<WorkflowNodeBranchPO> getByWorkflowCode(String workflowCode);

    /**
     * 根据工作流节点编码列表批量获取分支
     *
     * @param workflowNodeCodes 工作流节点编码列表
     * @return 分支列表
     */
    List<WorkflowNodeBranchPO> getByWorkflowNodeCodes(List<String> workflowNodeCodes);
}
