package com.basil.flow.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 工作流引擎类型枚举
 *
 * @author luole
 * @since 2026-11-25
 */
@AllArgsConstructor
@Getter
public enum WorkflowEngineTypeEnum {

    /**
     * 序列号驱动流程引擎（默认）
     * 节点按 serialNum 顺序执行，支持简单的条件跳转
     */
    SERIAL(0, "序列号驱动"),

    /**
     * 图结构驱动流程引擎
     * 支持条件分支逻辑节点，类似 if-elif-else 的多分支结构
     */
    GRAPH(1, "图驱动");

    /**
     * 引擎类型码
     */
    private final Integer code;

    /**
     * 引擎类型描述
     */
    private final String desc;

    /**
     * 根据类型码获取枚举
     *
     * @param code 类型码
     * @return 枚举值
     */
    public static WorkflowEngineTypeEnum getByCode(Integer code) {
        if (code == null) {
            return SERIAL;
        }
        for (WorkflowEngineTypeEnum type : values()) {
            if (type.getCode().equals(code)) {
                return type;
            }
        }
        return SERIAL;
    }
}
