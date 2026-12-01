package com.basil.flow.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Getter
@AllArgsConstructor
public enum OperatorEnum {
    EQ("EQ", "等于", "=",
            Arrays.asList(FieldType.STRING, FieldType.NUMBER, FieldType.DATE, FieldType.BOOLEAN, FieldType.ENUM),
            ValueShape.SINGLE),

    NE("NE", "不等于", "!=",
            Arrays.asList(FieldType.STRING, FieldType.NUMBER, FieldType.DATE, FieldType.BOOLEAN, FieldType.ENUM),
            ValueShape.SINGLE),

    GT("GT", "大于", ">",
            Arrays.asList(FieldType.NUMBER, FieldType.DATE),
            ValueShape.SINGLE),

    GE("GE", "大于等于", ">=",
            Arrays.asList(FieldType.NUMBER, FieldType.DATE),
            ValueShape.SINGLE),

    LT("LT", "小于", "<",
            Arrays.asList(FieldType.NUMBER, FieldType.DATE),
            ValueShape.SINGLE),

    LE("LE", "小于等于", "<=",
            Arrays.asList(FieldType.NUMBER, FieldType.DATE),
            ValueShape.SINGLE),

    BETWEEN("BETWEEN", "介于", "between",
            Arrays.asList(FieldType.NUMBER, FieldType.DATE),
            ValueShape.RANGE),

    IN("IN", "包含于", "in",
            Arrays.asList(FieldType.STRING, FieldType.NUMBER, FieldType.ENUM),
            ValueShape.LIST),

    NOT_IN("NOT_IN", "不包含于", "not in",
            Arrays.asList(FieldType.STRING, FieldType.NUMBER, FieldType.ENUM),
            ValueShape.LIST),

    LIKE("LIKE", "包含", "like",
            Collections.singletonList(FieldType.STRING),
            ValueShape.SINGLE),

    NOT_LIKE("NOT_LIKE", "不包含", "not like",
            Collections.singletonList(FieldType.STRING),
            ValueShape.SINGLE),

    STARTS_WITH("STARTS_WITH", "开头是", "startsWith",
            Collections.singletonList(FieldType.STRING),
            ValueShape.SINGLE),

    ENDS_WITH("ENDS_WITH", "结尾是", "endsWith",
            Collections.singletonList(FieldType.STRING),
            ValueShape.SINGLE),

    IS_NULL("IS_NULL", "为空", "is null",
            Arrays.asList(FieldType.STRING, FieldType.NUMBER, FieldType.DATE, FieldType.ENUM),
            ValueShape.NONE),

    IS_NOT_NULL("IS_NOT_NULL", "不为空", "is not null",
            Arrays.asList(FieldType.STRING, FieldType.NUMBER, FieldType.DATE, FieldType.ENUM),
            ValueShape.NONE);

    /** 操作符编码 */
    private final String code;
    /** 操作符名称 */
    private final String name;
    /** 操作符符号 */
    private final String symbol;
    /** 支持的数据类型 */
    private final List<FieldType> supportedTypes;
    /** 值形态 */
    private final ValueShape valueShape;

    /**
     * 值形态
     */
    public enum ValueShape {
        NONE,    // 无值（如IS_NULL）
        SINGLE,  // 单值
        LIST,    // 列表（如IN）
        RANGE    // 区间（如BETWEEN）
    }

    /**
     * 根据编码获取枚举
     */
    public static OperatorEnum fromCode(String code) {
        return Arrays.stream(values())
                .filter(e -> e.code.equals(code))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("未知操作符: " + code));
    }

    /**
     * 根据字段类型获取支持的操作符
     */
    public static List<OperatorEnum> getByFieldType(FieldType fieldType) {
        return Arrays.stream(values())
                .filter(e -> e.supportedTypes.contains(fieldType))
                .collect(Collectors.toList());
    }
}
