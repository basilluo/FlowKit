package com.basil.flow.model.po;

import com.baomidou.mybatisplus.annotation.TableName;
import com.basil.flow.common.base.model.BasePO;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * <p>
 * 审批流实例节点表(节点级别)
 * </p>
 *
 * @author
 * @since 2026-05-08
 */
@TableName("t_ems_workflow_instance_node")
@Data
public class EmsWorkflowInstanceNodePO extends BasePO implements Serializable {
    private static final long serialVersionUID = -9069681920181495345L;
    /**
     * 流程实例编码
     */
    private String workflowInstanceCode;

    /**
     * 节点编码
     */
    private String workflowNodeCode;

    /**
     * 节点类型：0：审批节点 1：抄送节点 2:逻辑节点 3：开始节点 4：结束节点
     */
    private Integer nodeType;

    /**
     * 节点状态 0待处理 1处理中 2已通过 -1已驳回
     */
    private Integer nodeStatus;

    /**
     * 审批方式(1:任意一人 2:所有人员 3:指定人员)
     */
    private Integer approvalMethod;

    /**
     * 到达时间
     *
     */
    private Date nodeArrivalTime;
    /**
     * 处理时间
     *
     */
    private Date nodeDealTime;
    /**
     * 运行时序列号
     * */
    private Integer serialNum;
}
