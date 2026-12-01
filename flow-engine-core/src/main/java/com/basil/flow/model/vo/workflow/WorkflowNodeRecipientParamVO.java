package com.basil.flow.model.vo.workflow;

import lombok.Data;

/**
 * 审批流程节点接收者规则 VO
 *
 * @author luole
 */
@Data
public class WorkflowNodeRecipientParamVO {

    /**
     * 参数值
     */
    private String paramValue;

    /**
     * 参数值描述
     */
    private String paramValueDesc;
}
