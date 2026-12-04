package com.basil.flow.model.dataObject.workflow;

import lombok.Data;

/**
 * 图引擎节点事件配置请求体
 *
 * @author luole
 */
@Data
public class GraphWorkflowNodeEventAddDO {

    /**
     * 前端事件ID（用于关联）
     */
    private String eventId;

    /**
     * 事件定义编码
     */
    private String eventCode;

    /**
     * 触发时机（固定 AFTER_LEAVE）
     */
    private String triggerPoint;

    /**
     * 参数配置（JSON 格式，可覆盖事件定义中的默认 paramSchema）
     */
    private String paramSchema;
}
