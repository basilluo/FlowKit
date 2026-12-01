package com.basil.flow.model.vo.workflow;

import lombok.Data;

/**
 * 图引擎节点分支 VO
 *
 * @author luole
 */
@Data
public class GraphWorkflowNodeBranchVO {

    /**
     * 分支ID（前端标识，对应后端的 branchNodeCode）
     */
    private String branchId;

    /**
     * 分支名称
     */
    private String branchName;

    /**
     * 分支类型：CONDITION-条件分支, ELSE-兜底分支
     */
    private String branchType;

    /**
     * 目标节点编码
     */
    private String targetNodeCode;

    /**
     * 排序号
     */
    private Integer sortOrder;

    /**
     * 条件组（每个分支只有一个条件组）
     */
    private WorkflowConditionGroupVO conditionGroup;
}
