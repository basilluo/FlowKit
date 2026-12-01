package com.basil.flow.model.po;

import com.baomidou.mybatisplus.annotation.TableName;
import com.basil.flow.common.base.model.BasePO;
import lombok.Data;

import java.io.Serializable;

/**
 * <p>
 * 审批流程节点接收者表
 * </p>
 *
 * @author
 * @since 2026-04-27
 */
@TableName("t_ems_workflow_node_recipient")
@Data
public class EmsWorkflowNodeRecipientPO extends BasePO implements Serializable {


    private static final long serialVersionUID = 6997830826553087780L;

    /**
     * 流程节点接收者规则编码
     */
    private String workflowNodeRecipientCode;
    /**
     * 流程节点编码
     */
    private String workflowNodeCode;

    /**
     * 审批规则类型(direct_supervisor直属上级 direct_up_up_supervisor直属上上级  designated_employee指定员工 designated_position指定岗位)
     */
    private String approvalRuleType;

    /**
     * 审批规则编码
     */
    private String ruleCode;

    /**
     * 参数类型 0:指定人员 1：指定岗位
     */
    private Integer paramType;

    /**
     * 参数值
     */
    private String paramValue;
}
