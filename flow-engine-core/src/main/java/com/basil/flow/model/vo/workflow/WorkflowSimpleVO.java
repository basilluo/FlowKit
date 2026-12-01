package com.basil.flow.model.vo.workflow;

import lombok.Data;
import lombok.experimental.Accessors;

/**
 * 审批流程简易 VO（下拉选择用）
 *
 * @author luole
 */
@Data
@Accessors(chain = true)
public class WorkflowSimpleVO {

    /**
     * 流程编码
     */
    private String workflowCode;

    /**
     * 流程名称
     */
    private String workflowName;

    /**
     * 状态 1=启用 0=禁用
     */
    private Integer status;
}
