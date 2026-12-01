package com.basil.flow.model;

import lombok.Data;

/**
 * @Author luole
 * description:
 */
@Data
public class WorkflowDTO {
    /**
     * 流程编码
     */
    private String workflowCode;

    /**
     * 流程名称
     */
    private String workflowName;

    /**
     * 流程类型(0:创建审批，1：完成审批 ，2：结算审批)
     */
    private Integer workflowType;

    /**
     * 业务类型:meeting_create:会议创建，meeting_completed:会议完成，meeting_settlement:会议结算，outer_create:院外创建，outer_completed:院外完成，outer_settlement:结算结算
     */
    private String businessType;

    /**
     * 省公司编码
     */
    private String companyCode;

    /**
     * 描述说明
     */
    private String description;
}
