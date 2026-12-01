package com.basil.flow.model.dataObject.workflow;

import lombok.Data;

/**
 * 流程定义分页查询请求
 */
@Data
public class WorkflowDefinitionQueryDO {

    private String workflowName;
    private String businessType;
    private String companyCode;
    private Integer status;

    private int pageNo = 1;
    private int pageSize = 10;
}
