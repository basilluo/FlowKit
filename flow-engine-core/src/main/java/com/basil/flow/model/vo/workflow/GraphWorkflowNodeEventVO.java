package com.basil.flow.model.vo.workflow;

import lombok.Data;

/**
 * 图引擎节点事件响应体
 *
 * @author luole
 */
@Data
public class GraphWorkflowNodeEventVO {

    /**
     * 事件定义编码
     */
    private String eventCode;

    /**
     * 事件名称
     */
    private String eventName;

    /**
     * 触发时机（BEFORE_ENTER/AFTER_LEAVE）
     */
    private String triggerPoint;

    /**
     * 执行顺序
     */
    private Integer execOrder;

    /**
     * 是否启用
     */
    private Boolean enabled;

    /**
     * 参数配置（JSON 格式，节点级别可覆盖事件定义的默认值）
     */
    private String paramSchema;
}
