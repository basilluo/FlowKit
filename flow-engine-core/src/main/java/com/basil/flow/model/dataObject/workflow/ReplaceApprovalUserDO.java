package com.basil.flow.model.dataObject.workflow;

import lombok.Data;

@Data
public class ReplaceApprovalUserDO {
    /**
     * 流程实例编码
     *
     */
    private String workflowInstanceCode;
    /**
     * 当前节点编码
     *
     */
    private String workflowInstanceNodeCode;
    /**
     * 原处理人
     *
     */
    private String oldApproveUserCode;
    /**
     * 新处理人
     *
     */
    private String newApproveUserCode;
}
