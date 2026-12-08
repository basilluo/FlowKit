package com.basil.flow.model.po;

import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.IdType;

import java.util.Date;

import com.baomidou.mybatisplus.annotation.TableId;
import com.basil.flow.common.base.model.BasePO;
import lombok.Data;

import java.io.Serializable;

/**
 * <p>
 * 节点事件绑定表
 * </p>
 *
 * @author
 * @since 2026-12-04
 */
@Data
@TableName("t_workflow_node_event")
public class WorkflowNodeEventPO extends BasePO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 工作流code
     */
    private String workflowCode;

    /**
     * 节点code
     */
    private String nodeCode;

    /**
     * 事件定义code
     */
    private String eventCode;

    /**
     * 触发时机(BEFORE_ENTER：进入节点前 AFTER_LEAVE：离开节点后)
     */
    private String triggerPoint;

    /**
     * 执行顺序（小的先执行）
     */
    private Integer execOrder;

    /**
     * 是否启用
     */
    private Boolean enabled;

    /**
     * 参数配置（JSON 格式，可覆盖事件定义中的默认 paramSchema）
     */
    private String paramSchema;
}
