package com.basil.flow.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 网关类型枚举
 */
@AllArgsConstructor
@Getter
public enum GatewayTypeEnum {

    XOR(1, "排他网关"),
    AND(2, "并行网关"),
    OR(3, "包容网关"),
    CONVERGE(4, "汇聚网关");

    private final Integer code;
    private final String desc;

    public static GatewayTypeEnum getByCode(Integer code) {
        if (code == null) return null;
        for (GatewayTypeEnum type : values()) {
            if (type.getCode().equals(code)) {
                return type;
            }
        }
        return null;
    }
}
