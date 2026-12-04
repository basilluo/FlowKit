package com.basil.flow.api.param;

import java.util.Map;

/**
 * 流程事件处理器接口
 * 第三方实现此接口并注册为 Spring Bean，即可自动注册为流程事件
 *
 * @author luole
 */
public interface FlowEventHandler {

    /**
     * 获取事件编码（全局唯一）
     * 此编码用于在事件定义表中关联事件处理器
     */
    String getEventCode();

    /**
     * 获取事件名称（显示用）
     */
    String getEventName();

    /**
     * 获取参数 Schema（JSON Schema 格式）
     * 用于定义事件执行时需要的参数格式
     * <p>
     * 示例：
     * {
     * "type": "object",
     * "properties": {
     * "notifyType": {
     * "type": "string",
     * "enum": ["SMS", "EMAIL", "WECHAT"],
     * "description": "通知类型"
     * },
     * "templateCode": {
     * "type": "string",
     * "description": "模板编码"
     * }
     * },
     * "required": ["notifyType"]
     * }
     */
    default String getParamSchema() {
        return null;
    }

    /**
     * 执行事件
     *
     * @param params 事件参数（由调用方传入，格式由 getParamSchema 定义）
     * @return 执行结果
     */
    EventExecuteResult execute(Map<String, Object> params);
}
