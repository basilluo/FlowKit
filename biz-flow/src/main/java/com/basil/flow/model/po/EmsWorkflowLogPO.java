package com.basil.flow.model.po;

import com.baomidou.mybatisplus.annotation.TableName;

import com.basil.flow.common.base.model.BasePO;
import lombok.Data;

import java.io.Serializable;

/**
 * <p>
 * 审批流程日志表
 * </p>
 *
 * @author
 * @since 2026-04-27
 */
@TableName("t_ems_workflow_log")
@Data
public class EmsWorkflowLogPO extends BasePO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 审批流程实例编码
     */
    private String workflowInstanceCode;
    /**
     * 审批节点编码
     */
    private String workflowNodeCode;

    /**
     * 节点审批备注
     */
    private String logText;
}
