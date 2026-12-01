package com.basil.flow.mq.dto;

import cn.hutool.core.util.StrUtil;
import lombok.ToString;

import javax.validation.constraints.NotBlank;

/**
 * @author dahei
 * @date 2026/4/7 18:01
 */
@ToString
public class DataDealDTO {
    /**
     * 数据渠道
     */
    @NotBlank(message = "数据渠道不能为空")
    private String channel;

    /**
     * 数据类型
     */
    @NotBlank(message = "数据类型不能为空")
    private String dataType;

    /**
     * 业务编码
     * */
    @NotBlank(message = "业务编码不能为空")
    private String businessCode;

    /**
     * 具体业务结构体
     * */
    private String data;
    /**
     * 策略key
     */
    private String strategyKey;

    /**
     * 策略 key
     */
    public String getStrategyKey() {
        return channel + StrUtil.UNDERLINE + dataType;
    }

    public String getChannel() {
        return channel;
    }

    public void setChannel(String channel) {
        this.channel = channel;
    }

    public String getDataType() {
        return dataType;
    }

    public void setDataType(String dataType) {
        this.dataType = dataType;
    }

    public String getBusinessCode() {
        return businessCode;
    }

    public void setBusinessCode(String businessCode) {
        this.businessCode = businessCode;
    }

    public String getData() {
        return data;
    }

    public void setData(String data) {
        this.data = data;
    }

    public void setStrategyKey(String strategyKey) {
        this.strategyKey = strategyKey;
    }
}
