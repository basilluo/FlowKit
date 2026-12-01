package com.basil.flow.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @Author luole
 * description:开关枚举
 */
@AllArgsConstructor
@Getter
public enum SwitchEnum {
    OPEN("on", "开启"),
    CLOSE("off", "关闭");
    private final String code;
    private final String name;
}
