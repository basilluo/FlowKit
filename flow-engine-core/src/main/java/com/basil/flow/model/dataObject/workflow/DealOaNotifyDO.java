package com.basil.flow.model.dataObject.workflow;

import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * @Author luole
 * description:
 */
@Data
public class DealOaNotifyDO {

    /**
     * 工作流编码
     */
    @NotBlank(message = "流程实例编码不能为空")
    private String workflowInstanceCode;
}
