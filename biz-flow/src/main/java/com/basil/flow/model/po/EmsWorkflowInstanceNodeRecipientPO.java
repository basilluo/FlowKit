package com.basil.flow.model.po;

import com.baomidou.mybatisplus.annotation.TableName;
import com.basil.flow.common.base.model.BasePO;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * <p>
 * 审批流实例节点接收人处理表
 * </p>
 *
 * @author
 * @since 2026-04-27
 */
@TableName("t_ems_workflow_instance_node_recipient")
@Data
public class EmsWorkflowInstanceNodeRecipientPO extends BasePO implements Serializable {


    private static final long serialVersionUID = -4681280311702163421L;
    /**
     * 审批流程实例编码
     */
    private String workflowInstanceCode;
    /**
     * 协会编码
     */
    private String associationCode;

    /**
     * 审批处理编码
     */
    private String recipientCode;
    /**
     * 审批层次编码
     */
    private String hierarchyCode;

    /**
     * 流程节点编码
     */
    private String workflowNodeCode;

    /**
     * 接收类型(1:任意一人 2:所有人员)
     */
    private Integer recipientType;

    /**
     * 节点类型：0：审批节点 1：抄送节点 2:逻辑节点 3：开始节点 4：结束节点
     */
    private Integer nodeType;

    /**
     * 审批方式 1:人工审批 2:自动通过
     */
    private Integer approvalMethod;

    /**
     * 审批人编码
     */
    private String approvalUserCode;

    /**
     * 审批人姓名
     */
    private String approvalUserName;

    /**
     * 转交人编码
     */
    private String transferUserCode;

    /**
     * 转交人姓名
     */
    private String transferUserName;

    /**
     * 审批状态(0：已提交，1:审批中 2:通过 3:挂起 -1:驳回)
     */
    private Integer status;

    /**
     * 审批时间
     */
    private Date approvalTime;

    /**
     * 业务到达时间
     */
    private Date arriveTime;
    /**
     * 审批意见
     */
    private String approvalOpinion;
}
