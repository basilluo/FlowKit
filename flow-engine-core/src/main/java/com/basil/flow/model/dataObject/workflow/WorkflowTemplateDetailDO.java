package com.basil.flow.model.dataObject.workflow;

import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * 查询审批流程模板详情请求体
 *
 * @author luole
 */
@Data
public class WorkflowTemplateDetailDO {

    /**
     * 流程编码
     */
    @NotBlank(message = "流程编码不能为空")
    private String workflowCode;
}
