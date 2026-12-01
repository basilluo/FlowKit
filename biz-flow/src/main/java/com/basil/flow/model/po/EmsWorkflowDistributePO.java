package com.basil.flow.model.po;

import com.baomidou.mybatisplus.annotation.TableName;

import com.basil.flow.common.base.model.BasePO;
import lombok.Data;

import java.io.Serializable;

/**
 * <p>
 * 审批模版分配表
 * </p>
 *
 * @author
 * @since 2026-08-05
 */
@Data
@TableName("t_ems_workflow_distribute")
public class EmsWorkflowDistributePO extends BasePO implements Serializable {


    private static final long serialVersionUID = 6373625592141521025L;

    /**
     * 分配编码
     *
     */
    private String distributeCode;

    /**
     * 流程编码
     */
    private String workflowCode;
    /**
     * 业务类型:meeting_create:会议创建，meeting_completed:会议完成，meeting_settlement:会议结算，outer_create:院外创建，outer_completed:院外完成，outer_settlement:结算结算
     */
    private String businessType;

    /**
     * 省公司（协会）编码
     */
    private String organizationCode;
    /**
     * 是否启用 0:否 1:是
     */
    private Boolean isEnabled;

}
