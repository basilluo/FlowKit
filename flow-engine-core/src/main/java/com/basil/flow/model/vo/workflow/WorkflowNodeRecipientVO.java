package com.basil.flow.model.vo.workflow;

import lombok.Data;

import java.util.List;

/**
 * 审批流程节点接收者规则 VO
 *
 * @author luole
 */
@Data
public class WorkflowNodeRecipientVO {

    /**
     * 接收者规则编码（用于前端编辑时标识记录）
     */
    private String workflowNodeRecipientCode;

    /**
     * 规则编码
     */
    private String ruleCode;

    /**
     * 审批规则类型
     */
    private String approvalRuleType;

    /**
     * 参数类型 0=指定人员 1=指定岗位
     */
    private Integer paramType;
    /**
     * 参数列表
     * */
    private List<WorkflowNodeRecipientParamVO> paramList;
}
