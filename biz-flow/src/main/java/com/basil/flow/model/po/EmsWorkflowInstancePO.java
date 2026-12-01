package com.basil.flow.model.po;

import com.baomidou.mybatisplus.annotation.TableName;
import com.basil.flow.common.base.model.BasePO;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * <p>
 * 审批流程实例表
 * </p>
 *
 * @author
 * @since 2026-04-27
 */
@TableName("t_ems_workflow_instance")
@Data
public class EmsWorkflowInstancePO extends BasePO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 审批业务编码
     */
    private String workflowInstanceCode;

    /**
     * 提交用户编码
     */
    private String submitUserCode;
    /**
     * 协会编码
     */
    private String associationCode;

    /**
     * 审批业务类型:meeting_create:会议创建，meeting_completed:会议完成，meeting_settlement:会议结算，outer_create:院外创建，outer_completed:院外完成，outer_settlement:结算结算
     */
    private String businessType;

    /**
     * 业务单据编码
     */
    private String businessCode;

    /**
     * 审批状态(0:已提交 1:审批中 2:通过 -1:驳回 9:已结束)
     */
    private Integer status;

    /**
     * 审批流程编码
     */
    private String workflowCode;

    /**
     * 当前节点序号
     */
    private Integer currentSerialNum;

    /**
     * 流程开始时间
     */
    private Date beginTime;

    /**
     * 流程结束时间
     */
    private Date endTime;
    /**
     * 审批流快照
     */
    private String workflowSnapshot;
    /**
     * 业务单据快照
     */
    private String businessSnapshot;
    /**
     * 实例描述
     */
    private String description;
}
