package com.basil.flow.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum EventTriggerPointEnum {
    AFTER_LEAVE("AFTER_LEAVE", "执行节点后"),
    BEFORE_EXECUTE("BEFORE_EXECUTE", "执行节点前");
    private String code;
    private String desc;
}
