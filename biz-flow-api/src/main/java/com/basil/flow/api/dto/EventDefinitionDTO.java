package com.basil.flow.api.dto;

import lombok.Data;

/**
 * 事件定义 DTO
 *
 * @author luole
 */
@Data
public class EventDefinitionDTO {

    /**
     * 事件编码（全局唯一）
     */
    private String eventCode;

    /**
     * 事件名称
     */
    private String eventName;

    /**
     * 事件描述
     */
    private String eventDesc;

    /**
     * Spring Bean 名称
     */
    private String beanName;

    /**
     * 分类：NOTIFY-通知, DATA-数据, INTEGRATION-集成, CUSTOM-自定义
     */
    private String category;

    /**
     * 参数 Schema（JSON Schema 格式）
     */
    private String paramSchema;

    /**
     * 默认是否异步
     */
    private Boolean defaultAsync;

    /**
     * 默认超时时间（秒）
     */
    private Integer defaultTimeout;

    /**
     * 默认重试次数
     */
    private Integer defaultRetryTimes;

    /**
     * 默认失败策略：CONTINUE-继续, ABORT-中断, RETRY-重试
     */
    private String defaultFailStrategy;

    /**
     * 是否内置事件（由后端根据分类自动设置）
     */
    private Boolean builtIn;
}
