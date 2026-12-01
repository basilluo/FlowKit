package com.basil.flow.model.dataObject.workflow;

import lombok.Data;

/**
 * @Author luole
 * description:
 */
@Data
public class WorkflowBusinessDO {
    /**
     * 审批流实例code
     */
    private String workflowInstanceCode;
    /**
     * 业务类型
     */
    private String businessType;
    /**
     * 业务编码
     */
    private String businessCode;
    /**
     * 账户code
     * */
    private String accountCode;
}
