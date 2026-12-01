package com.basil.flow.model.dataObject.workflow;

import com.basil.flow.common.enums.WorkflowNodeTypeEnum;
import lombok.Data;
import org.hibernate.validator.constraints.Length;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * 编辑审批流程节点请求体（嵌套在 WorkflowTemplateEditDO 中）
 *
 * @author luole
 */
@Data
public class WorkflowNodeEditDO {

    /**
     * 节点编码——为空表示新增节点
     */
    private String workflowNodeCode;

    /**
     * 节点名称
     */
    @NotBlank(message = "节点名称不能为空")
    @Length(max = 50, message = "节点名称不超过50个字")
    private String workflowNodeName;

    /**
     * 节点序号（同一流程内唯一）
     */
    @NotNull(message = "节点序号不能为空")
    private Integer serialNum;

    /**
     * 审批方式 1=任一(或签) 2=所有(会签) 3=指定
     */
    @NotNull(message = "审批方式不能为空")
    private Integer approvalMethod;

    /**
     * 节点类型 0=审批 1=抄送 2=逻辑 3=开始 4=结束
     *
     * @see WorkflowNodeTypeEnum
     */
    @NotNull(message = "节点类型不能为空")
    private Integer nodeType;

    /**
     * 接收类型 1=人工审批 2=自动通过
     */
    private Integer recipientType;

    /**
     * 节点接收者规则列表
     */
    @Valid
    private List<WorkflowNodeRecipientEditDO> recipientList;

    /**
     * 节点条件组（用于条件分支，每个节点只有一个条件组）
     */
    @Valid
    private WorkflowConditionGroupEditDO conditionGroup;
}
