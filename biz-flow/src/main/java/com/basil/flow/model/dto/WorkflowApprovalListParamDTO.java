package com.basil.flow.model.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.util.List;

@Data
public class WorkflowApprovalListParamDTO {
    /**
     * 当前协会编码
     */
    @NotBlank(message = "当前机构编码不能为空")
    private String organizationCode;
    /**
     * 流程实例编码
     *
     */
    private String workflowInstanceCode;
    /**
     * 流程类型
     *
     */
    private List<String> businessTypeList;
    /**
     * 提交人
     *
     */
    private String submitUserCode;
    /**
     * 审批人编码
     *
     */
    private String approvalUserCode;
    /**
     * 提交时间从
     *
     */
    private String submitTimeStart;
    /**
     * 提交时间至
     *
     */
    private String submitTimeEnd;
    private Integer pageNo;
    private Integer pageSize;
}
