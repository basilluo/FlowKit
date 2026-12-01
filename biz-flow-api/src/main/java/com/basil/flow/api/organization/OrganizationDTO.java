package com.basil.flow.api.organization;

import lombok.Data;

import java.io.Serializable;

/**
 * 组织机构 DTO — SDK 对外传输对象，由调用方实现 OrganizationQueryService 时返回
 *
 * @author FlowEngine
 */
@Data
public class OrganizationDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 组织机构编码 */
    private String orgCode;

    /** 组织机构名称 */
    private String orgName;

    /** 上级组织机构编码 */
    private String parentOrgCode;

    /** 组织机构层级（从1开始） */
    private Integer level;

    /** 组织机构类型（如：公司、部门、小组等） */
    private String orgType;

    /** 状态（1-启用，0-禁用），参考 YesOrNoEnum */
    private Integer status;

    /** 负责人账户编码 */
    private String leaderAccountCode;

    public OrganizationDTO() {
    }

    public OrganizationDTO(String orgCode, String orgName) {
        this.orgCode = orgCode;
        this.orgName = orgName;
        this.status = 1;
    }

    public OrganizationDTO(String orgCode, String orgName, String parentOrgCode) {
        this.orgCode = orgCode;
        this.orgName = orgName;
        this.parentOrgCode = parentOrgCode;
        this.status = 1;
    }
}
