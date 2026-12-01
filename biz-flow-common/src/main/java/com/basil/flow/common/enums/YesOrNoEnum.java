package com.basil.flow.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @Author luole
 **/
@AllArgsConstructor
@Getter
public enum YesOrNoEnum {
    /**
     * 启用,是
     */
    YES(1, "启用"),
    /**
     * 停用，否
     */
    NO(0, "停用");

    private Integer value;
    private String desc;
}
