package com.basil.flow.model.dataObject.workflow;

import com.basil.flow.common.base.model.PageQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 审批流分配规则分页查询请求体
 *
 * @author luole
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class WorkflowDistributeQueryDO extends PageQuery {

    /**
     * 流程编码（精确匹配）
     */
    private String workflowCode;

    /**
     * 业务类型（精确匹配）
     */
    private String businessType;

    /**
     * 省公司（协会）编码（精确匹配）
     */
    private String organizationCode;
}
