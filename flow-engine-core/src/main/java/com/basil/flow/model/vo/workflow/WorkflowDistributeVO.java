package com.basil.flow.model.vo.workflow;

import lombok.Data;

/**
 * 审批流程分配规则 VO
 *
 * @author luole
 */
@Data
public class WorkflowDistributeVO {

    /**
     * 业务类型
     */
    private String businessType;

    /**
     * 组织编码
     */
    private String organizationCode;
}
