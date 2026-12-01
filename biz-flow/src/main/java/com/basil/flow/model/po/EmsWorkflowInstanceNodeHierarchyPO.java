package com.basil.flow.model.po;

import com.baomidou.mybatisplus.annotation.TableName;
import com.basil.flow.common.base.model.BasePO;
import lombok.Data;

import java.io.Serializable;

/**
 * <p>
 * 审批流程实例节点审批层次表
 * </p>
 *
 * @author
 * @since 2026-04-27
 */
@TableName("t_ems_workflow_instance_node_hierarchy")
@Data
public class EmsWorkflowInstanceNodeHierarchyPO extends BasePO implements Serializable {


    private static final long serialVersionUID = -2427336769564535517L;
    /**
     * 审批层次编码
     */
    private String hierarchyCode;
    /**
     * 审批业务编码
     */
    private String workflowInstanceCode;

    /**
     * 流程节点编码
     */
    private String workflowNodeCode;

    /**
     * 审批人编码
     */
    private String approvalUserCode;

    /**
     * 是否生产代办事项 0：未生成 1：已生成
     */
    private Integer postedFlag;
}
