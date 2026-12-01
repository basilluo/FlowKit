package com.basil.flow.api.account;

import lombok.Data;

import java.io.Serializable;

/**
 * 账户信息 DTO — SDK 对外传输对象，由调用方实现 AccountQueryService 时返回
 */
@Data
public class AccountDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 账户编码 */
    private String accountCode;

    /** 员工姓名 */
    private String employeeName;

    /** 在职状态（1-在职，0-离职），参考 YesOrNoEnum */
    private Integer activeStatus;

    /** 账号状态（1-启用，0-禁用），参考 YesOrNoEnum */
    private Integer status;

    public AccountDTO() {
    }

    public AccountDTO(String accountCode, String employeeName) {
        this.accountCode = accountCode;
        this.employeeName = employeeName;
        this.activeStatus = 1;
        this.status = 1;
    }

}
