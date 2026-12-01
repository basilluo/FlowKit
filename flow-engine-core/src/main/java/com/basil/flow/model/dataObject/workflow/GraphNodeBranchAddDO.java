package com.basil.flow.model.dataObject.workflow;

import lombok.Data;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;

/**
 * 图引擎节点分支配置（条件分支节点使用）
 *
 * @author luole
 */
@Data
public class GraphNodeBranchAddDO {

    /**
     * 前端分支ID（用于关联连线，后端不使用此值作为branchCode）
     */
    private String branchId;

    /**
     * 分支名称
     */
    private String branchName;

    /**
     * 分支类型：CONDITION-条件分支, ELSE-兜底分支
     */
    @NotBlank(message = "分支类型不能为空")
    private String branchType;

    /**
     * 目标节点ID（前端ID）
     */
    private String targetNodeId;

    /**
     * 排序号
     */
    private Integer sortOrder;

    /**
     * 条件组配置（每个分支只有一个条件组）
     */
    @Valid
    private WorkflowConditionGroupAddDO conditionGroup;
}
