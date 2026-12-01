package com.basil.flow.model.dataObject.workflow;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 启用/禁用审批流程模板请求体
 *
 * @author luole
 */
@Data
public class WorkflowTemplateChangeStatusDO {

    /**
     * 流程编码
     */
    @NotBlank(message = "流程编码不能为空")
    private String workflowCode;

    /**
     * 状态 1=启用 0=禁用
     */
    @NotNull(message = "状态不能为空")
    private Integer status;
}
