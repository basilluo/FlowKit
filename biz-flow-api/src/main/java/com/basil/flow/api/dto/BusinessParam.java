package com.basil.flow.api.dto;

import lombok.Data;

@Data
public class BusinessParam {
    /**
     * 提交人账户编码
     *
     */
    private String submitUserCode;
    /**
     * 协会机构编码
     *
     */
    private String organizationCode;
    /**
     * 业务单据编码
     *
     */
    private String businessCode;
    /**
     * 业务单据类型
     *
     */
    private String businessType;
}
