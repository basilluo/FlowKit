package com.basil.flow.api.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 事件分类枚举
 * <p>
 * 内置事件类型通过 handlerBeanName / handlerEventCode 直接关联到对应的处理器，
 * 无需额外的 switch/map 映射。
 *
 * @author luole
 */
@Getter
@AllArgsConstructor
public enum EventCategoryEnum {

    /**
     * 消息通知类事件（内置）
     * 通过 MQ 发送消息通知
     */
    NOTIFY("NOTIFY", "消息通知", "notifyEventHandler", "builtin_notify"),

    /**
     * 数据类事件（内置）
     * 数据同步/变更类事件
     */
    DATA("DATA", "数据同步", "dataEventHandler", "builtin_data"),

    /**
     * 集成调用类事件（内置）
     * 调用外部 API
     */
    INTEGRATION("INTEGRATION", "集成调用", "integrationEventHandler", "builtin_integration"),

    /**
     * 自定义事件
     * 需要用户实现 FlowEventHandler 接口并指定 Bean 名称
     */
    CUSTOM("CUSTOM", "自定义事件", null, null);

    private final String code;
    private final String desc;
    /**
     * 内置处理器 Bean 名称（CUSTOM 为 null）
     */
    private final String handlerBeanName;
    /**
     * 内置处理器事件编码（CUSTOM 为 null）
     */
    private final String handlerEventCode;

    /**
     * 是否为内置事件（不需要指定 Bean 名称）
     */
    public boolean isBuiltIn() {
        return this != CUSTOM;
    }

    public static EventCategoryEnum getByCode(String code) {
        for (EventCategoryEnum e : values()) {
            if (e.code.equals(code)) {
                return e;
            }
        }
        return null;
    }
}
