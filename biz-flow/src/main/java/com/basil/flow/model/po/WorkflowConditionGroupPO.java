package com.basil.flow.model.po;
import com.baomidou.mybatisplus.annotation.TableName;
import com.basil.flow.common.base.model.BasePO;
import lombok.Data;

import java.io.Serializable;
/**
 * <p>
 * 工作流条件组表（支持嵌套）
 * </p>
 *
 * @author 
 * @since 2026-11-18
 */
@Data
@TableName("t_workflow_condition_group")
public class WorkflowConditionGroupPO extends BasePO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 所属工作流编码
     */
    private String workflowCode;

    /**
     * 父条件组code，NULL表示顶层组
     */
    private String parentGroupCode;

    /**
     * 条件组code
     */
    private String groupCode;

    /**
     * 关联的连线ID（顶层组时使用）
     */
    private Long transitionId;

    /**
     * 关联的节点code（节点级条件时使用时关联节点编码，分支节点使用时关联分支节点编码）
     */
    private String nodeCode;

    /**
     * 逻辑类型：AND-且, OR-或, NOT-非
     */
    private String logicType;

    /**
     * 条件组名称，便于识别
     */
    private String groupName;

    /**
     * 条件组描述
     */
    private String description;

    /**
     * 是否隐式组：1-系统自动创建（单条件场景），0-用户创建
     */
    private Boolean isImplicit;

    /**
     * 排序号（同级组之间的顺序）
     */
    private Integer sortOrder;

    /**
     * 是否启用：1-启用, 0-禁用
     */
    private Boolean enabled;
}
