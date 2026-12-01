package com.basil.flow.model.dataObject.workflow;

import com.basil.flow.common.base.model.PageQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 审批流程模板分页列表请求体
 *
 * @author luole
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class WorkflowTemplateListDO extends PageQuery {

    /**
     * 流程名称（模糊匹配）
     */
    private String workflowName;

    /**
     * 状态筛选 1=启用 0=禁用
     */
    private Integer status;

    /**
     * 业务类型筛选（通过 distribute 关联）
     */
    private String businessType;
}
