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
 * 事件定义表
 * </p>
 *
 * @author
 * @since 2026-12-04
 */
@TableName("t_event_definition")
@Data
public class EventDefinitionPO extends BasePO implements Serializable {

    private static final long serialVersionUID = 1L;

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
     * Spring Bean名称
     */
    private String beanName;

    /**
     * 分类：NOTIFY-通知, DATA-数据, INTEGRATION-集成, CUSTOM-自定义
     */
    private String category;

    /**
     * 参数Schema（JSON Schema格式）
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
}
