package com.basil.flow.model.po;

import com.baomidou.mybatisplus.annotation.TableName;
import com.basil.flow.common.base.model.BasePO;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 流程运行时令牌表
 */
@TableName("t_ems_workflow_instance_token")
@Data
@Deprecated
public class EmsWorkflowInstanceTokenPO extends BasePO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 令牌编码
     */
    private String tokenCode;

    /**
     * 实例编码
     */
    private String workflowInstanceCode;

    /**
     * 当前所在节点编码
     */
    private String nodeCode;

    /**
     * 状态: 0-活跃 1-已消费 2-挂起
     */
    private Integer tokenStatus;

    /**
     * 父令牌编码（用于并行分支追踪）
     */
    private String parentTokenCode;

    /**
     * 到达当前节点时间
     */
    private Date arriveTime;
}