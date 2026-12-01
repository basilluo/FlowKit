package com.basil.flow.model.vo.workflow;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.util.Date;
import java.util.List;

/**
 * 流程定义详情
 */
@Data
public class WorkflowDefinitionDetailVO {

    private String workflowCode;
    private String workflowName;
    private String businessType;
    private String companyCode;
    private String description;
    private Integer status;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date gmtCreate;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date gmtModified;

    private List<WorkflowDefinitionNodeVO> nodes;
    private List<WorkflowDefinitionTransitionVO> transitions;
    private List<WorkflowDefinitionGatewayVO> gateways;

    @Data
    public static class WorkflowDefinitionNodeVO {
        private String workflowNodeCode;
        private String workflowNodeName;
        private Integer serialNum;
        private Integer nodeType;
        private Integer approvalMethod;
        private Integer recipientType;
        private String entryFunction;
        private List<WorkflowDefinitionRecipientVO> recipients;
    }

    @Data
    public static class WorkflowDefinitionRecipientVO {
        private String approvalRuleType;
        private String ruleCode;
        private Integer paramType;
        private String paramValue;
    }

    @Data
    public static class WorkflowDefinitionTransitionVO {
        private String transitionCode;
        private String transitionName;
        private String fromNodeCode;
        private String toNodeCode;
        private String conditionExpr;
        private String conditionDesc;
        private Integer priority;
    }

    @Data
    public static class WorkflowDefinitionGatewayVO {
        private String gatewayCode;
        private Integer gatewayType;
        private String defaultTarget;
    }
}
