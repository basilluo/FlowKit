package com.basil.flow.model.dataObject.workflow;

import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * 复制审批流程模板请求体
 *
 * @author luole
 */
@Data
public class WorkflowTemplateCopyDO {

    /**
     * 源流程编码
     */
    @NotBlank(message = "源流程编码不能为空")
    private String sourceWorkflowCode;

    /**
     * 新流程名称
     */
    @NotBlank(message = "新流程名称不能为空")
    private String newWorkflowName;
}
