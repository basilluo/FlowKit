package com.basil.flow.model.dataObject.workflow;

import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * 通过 workflowCode 操作流程定义
 */
@Data
public class WorkflowDefinitionCodeDO {

    @NotBlank(message = "流程编码不能为空")
    private String workflowCode;
}
