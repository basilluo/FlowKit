package com.basil.flow.model.po;

import com.baomidou.mybatisplus.annotation.TableName;
import com.basil.flow.common.base.model.BasePO;
import lombok.Data;

import java.io.Serializable;

/**
 * <p>
 * 审批流程定义表
 * </p>
 *
 * @author
 * @since 2026-04-27
 */
@TableName("t_ems_workflow")
@Data
public class EmsWorkflowPO extends BasePO implements Serializable {

    private static final long serialVersionUID = 9156874912107439201L;
    /**
     * 流程编码
     */
    private String workflowCode;

    /**
     * 流程名称
     */
    private String workflowName;


    /**
     * 是否默认审批流
     */
    private Boolean isDefault;

    /**
     * 状态(1正常 0禁用)
     */
    private Integer status;

    /**
     * 流程引擎类型 0: 默认序列号流程引擎 1: 图驱动流程引擎
     * */
    private Integer engineType;

    /**
     * 描述说明
     */
    private String description;
}
