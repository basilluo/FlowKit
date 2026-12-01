package com.basil.flow.model.po;

import com.baomidou.mybatisplus.annotation.TableName;
import com.basil.flow.common.base.model.BasePO;
import lombok.Data;

import java.io.Serializable;

/**
 * <p>
 * 审批流程节点定义表
 * </p>
 *
 * @author
 * @since 2026-04-27
 */
@TableName("t_ems_workflow_node")
@Data
public class EmsWorkflowNodePO extends BasePO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 流程编码
     */
    private String workflowCode;

    /**
     * 流程节点编码
     */
    private String workflowNodeCode;

    /**
     * 流程节点名称
     */
    private String workflowNodeName;

    /**
     * 节点序号
     */
    private Integer serialNum;

    /**
     * 审批方式(1:任意一人 2:所有人员 3:指定人员)
     */
    private Integer approvalMethod;

    /**
     * 节点类型：0：审批节点 1：抄送节点 2:条件分支逻辑节点 3：开始节点 4：结束节点
     */
    private Integer nodeType;

    /**
     * 节点接收类型 1:人工审批 2:自动通过
     */
    private Integer recipientType;

    /**
     * 进入条件函数（用于逻辑/网关节点的判定函数标识）
     */
    //private String entryFunction;
    /**
     * 画布坐标位置
     * */
    private String layout;

}
