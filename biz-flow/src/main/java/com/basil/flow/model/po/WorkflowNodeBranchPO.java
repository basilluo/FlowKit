package com.basil.flow.model.po;
import com.baomidou.mybatisplus.annotation.TableName;
import com.basil.flow.common.base.model.BasePO;
import lombok.Data;

import java.io.Serializable;
/**
 * <p>
 * 流程分支表
 * </p>
 *
 * @author 
 * @since 2026-11-25
 */
@Data
@TableName("t_workflow_node_branch")
public class WorkflowNodeBranchPO extends BasePO implements Serializable {

    private static final long serialVersionUID = 1L;
    /**
     * 工作流编码
     */
    private String workflowCode;

    /**
     * 工作流节点编码
     */
    private String workflowNodeCode;

    /**
     * 分支编码（节点内唯一，如 if, elif_1, elif_2, else）
     */
    private String branchNodeCode;

    /**
     * 分支名称
     */
    private String branchName;

    /**
     * 分支类型：CONDITION-条件分支, ELSE-兜底分支, DEFAULT-默认分支
     */
    private String branchType;

    /**
     * 条件组编码
     */
    private String conditionGroupCode;

    /**
     * 下个工作流节点编码
     */
    private String targetNodeCode;

    private Integer sortOrder;

    /**
     * 是否启用
     */
    private Boolean enabled;
}
