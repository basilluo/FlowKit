package com.basil.flow.model;

import lombok.Data;

/**
 * @Author luole
 * description:
 */
@Data
public class WorkflowNodeRecipientDTO {
    /**
     * 序列号
     */
    private Integer serialNum;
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
