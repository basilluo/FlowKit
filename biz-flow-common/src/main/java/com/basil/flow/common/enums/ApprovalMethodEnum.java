package com.basil.flow.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @Author luole
 * description:
 */
@AllArgsConstructor
@Getter
public enum ApprovalMethodEnum {

    MANUAL(1, "人工审批"),
    AUTO(2, "自动审批");
    private Integer code;
    private String name;
}
