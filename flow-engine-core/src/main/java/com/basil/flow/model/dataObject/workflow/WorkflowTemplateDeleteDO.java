package com.basil.flow.model.dataObject.workflow;

import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * 删除审批流程模板请求体
 *
 * @author luole
 */
@Data
public class WorkflowTemplateDeleteDO {

    /**
     * 流程编码
     */
    @NotBlank(message = "流程编码不能为空")
    private String workflowCode;
}
