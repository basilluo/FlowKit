package com.basil.flow.model.dataObject.workflow;

import lombok.Data;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import java.util.List;

/**
 * 保存完整流程定义请求
 */
@Data
public class WorkflowDefinitionSaveDO {

    /** 更新时传入，创建时留空 */
    private String workflowCode;

    @NotBlank(message = "流程名称不能为空")
    private String workflowName;

    @NotBlank(message = "业务类型不能为空")
    private String businessType;

    private String companyCode;
    private String description;

    @Valid
    private List<WorkflowDefinitionNodeDO> nodes;

    private List<WorkflowDefinitionTransitionDO> transitions;

    private List<WorkflowDefinitionGatewayDO> gateways;

    @Data
    public static class WorkflowDefinitionNodeDO {
        @NotBlank(message = "节点编码不能为空")
        private String workflowNodeCode;

        @NotBlank(message = "节点名称不能为空")
        private String workflowNodeName;

        private Integer serialNum;
        private Integer nodeType;
        private Integer approvalMethod;
        private Integer recipientType;
        private String entryFunction;

        private List<WorkflowDefinitionRecipientDO> recipients;
    }

    @Data
    public static class WorkflowDefinitionRecipientDO {
        private String approvalRuleType;
        private String ruleCode;
        private Integer paramType;
        private String paramValue;
    }

    @Data
    public static class WorkflowDefinitionTransitionDO {
        @NotBlank(message = "连线编码不能为空")
        private String transitionCode;

        private String transitionName;

        @NotBlank(message = "源节点编码不能为空")
        private String fromNodeCode;

        @NotBlank(message = "目标节点编码不能为空")
        private String toNodeCode;

        private String conditionExpr;
        private String conditionDesc;
        private Integer priority;
    }

    @Data
    public static class WorkflowDefinitionGatewayDO {
        @NotBlank(message = "网关编码不能为空")
        private String gatewayCode;

        private Integer gatewayType;
        private String defaultTarget;
    }
}
