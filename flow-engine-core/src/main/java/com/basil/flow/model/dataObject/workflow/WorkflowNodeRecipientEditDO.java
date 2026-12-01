package com.basil.flow.model.dataObject.workflow;

import com.basil.flow.api.param.ApprovalRule;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.util.List;

/**
 * 编辑审批流程节点接收者规则请求体（嵌套在 WorkflowNodeEditDO 中）
 *
 * @author luole
 */
@Data
public class WorkflowNodeRecipientEditDO {

    /**
     * 接收者规则编码（有值表示更新，无值表示新增）
     */
    private String workflowNodeRecipientCode;

    /**
     * 规则编码
     */
    private String ruleCode;

    /**
     * 审批规则类型: direct_supervisor / direct_up_supervisor /
     * designated_employee / designated_position / submitter / person_of_association
     *
     * @see ApprovalRule
     */
    @NotBlank(message = "审批规则类型不能为空")
    private String approvalRuleType;

    /**
     * 参数类型 0=指定人员 1=指定岗位
     */
    private Integer paramType;

    /**
     * 参数值（多选）
     */
    private List<String> paramValueList;
}
