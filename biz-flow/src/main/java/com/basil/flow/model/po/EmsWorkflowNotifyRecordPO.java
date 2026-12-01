package com.basil.flow.model.po;

import com.baomidou.mybatisplus.annotation.TableName;
import com.basil.flow.common.base.model.BasePO;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * <p>
 * 审批抄送通知表
 * </p>
 *
 * @author
 * @since 2026-04-27
 */
@TableName("t_ems_workflow_instance_notify_record")
@Data
public class EmsWorkflowNotifyRecordPO extends BasePO implements Serializable {

    private static final long serialVersionUID = -5263819242207873176L;
    /**
     * 审批流程code
     */
    private String workflowCode;
    /**
     * 协会编码
     */
    private String associationCode;
    /**
     * 流程实例编码
     */
    private String workflowInstanceCode;

    /**
     * 流程节点编码
     */
    private String workflowNodeCode;

    /**
     * 通知员工编码
     */
    private String notifyUserCode;

    /**
     * 通知员工名称
     */
    private String notifyUserName;

    /**
     * 抄送状态：0：待抄送，1已抄送 2:已查阅
     */
    private Integer notifyStatus;

    /**
     * 通知时间
     */
    private Date notifyTime;
}
