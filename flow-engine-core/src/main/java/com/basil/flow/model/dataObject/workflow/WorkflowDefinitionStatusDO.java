package com.basil.flow.model.dataObject.workflow;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 启用/禁用流程定义
 */
@Data
public class WorkflowDefinitionStatusDO {

    @NotBlank(message = "流程编码不能为空")
    private String workflowCode;

    @NotNull(message = "状态不能为空")
    private Integer status;
}
