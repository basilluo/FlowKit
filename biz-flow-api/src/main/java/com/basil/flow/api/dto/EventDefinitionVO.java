package com.basil.flow.api.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.util.Date;

/**
 * 事件定义 VO（返回给前端）
 *
 * @author luole
 */
@Data
public class EventDefinitionVO {

    /**
     * 事件编码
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
     * 状态：ENABLED-启用, DISABLED-禁用
     */
    private String status;

    /**
     * 是否内置事件
     */
    private Boolean builtIn;

    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date gmtCreate;

    /**
     * 修改时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date gmtModified;
}
