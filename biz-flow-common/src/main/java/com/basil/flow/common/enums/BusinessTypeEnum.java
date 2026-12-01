package com.basil.flow.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @Author luole
 * description:
 */
@AllArgsConstructor
@Getter
public enum BusinessTypeEnum {
    MEETING_CREATE("meeting_create", "会议创建审批", "create"),
    MEETING_COMPLETED("meeting_completed", "会议完成审批", "completed"),
    MEETING_SETTLEMENT("meeting_settlement", "会议结算审批", "settlement"),


    OUTER_CREATE("outer_create", "院外活动创建审批", "create"),
    OUTER_COMPLETED("outer_completed", "院外活动完成审批", "completed"),
    OUTER_SETTLEMENT("outer_settlement", "院外活动结算审批", "settlement");

    /*    OUTER_PATIENT_CREATE("outer_patient_create", "院外患者创建审批"),
        OUTER_PATIENT_COMPLETED("outer_patient_completed", "院外患者完成创建审批"),
        OUTER_PATIENT_SETTLEMENT("outer_patient_settlement", "院外患者对公结算审批");*/
    private final String code;
    private final String name;
    private final String type;


    public static BusinessTypeEnum getByCode(String value) {
        if (value == null) {
            return null;
        }
        for (BusinessTypeEnum e : BusinessTypeEnum.values()) {
            if (e.code.equals(value)) {
                return e;
            }
        }
        return null;
    }

    public static List<String> getByType(String value) {
        if (value == null) {
            return Collections.emptyList();
        }
        List<BusinessTypeEnum> list = new ArrayList<>();
        for (BusinessTypeEnum e : BusinessTypeEnum.values()) {
            if (e.type.equals(value)) {
                list.add(e);
            }
        }
        return list.stream().map(BusinessTypeEnum::getCode).collect(Collectors.toList());
    }
}

