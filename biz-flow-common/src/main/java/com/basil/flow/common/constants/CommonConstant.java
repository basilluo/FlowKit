package com.basil.flow.common.constants;

/**
 * @Author luole
 * description:
 */
public class CommonConstant {
    /**
     * 三级等保双因子开关-1开
     */
    public static final Integer SECURITY_SWITCH_OPEN = 1;
    public static final String EMS_PLATFORM = "EMS";
    /**
     * usp应用授权接口地址
     */
    public static final String USP_SERVER_AUTH_USL = "/openauth/auth";
    public static final String INIT_PASSWORD = "xl123456";
    public static final String SUPER_ACCOUNT_NAME = "超级管理员";

    /**
     * 不存在的组织编码
     */
    public static final String NOT_EXIST_ORG = "notExistOrg";
    public static final String SYSTEM = "系统";
    public static final String PUSH_CHANNEL = "oa";
    public static final String SIGN_IN_EXPIRE_TIPS = "二维码生效时间为会前%s小时至会后%s小时参会人通过微信扫描签到二维码进行签到";

    public static final String MDM_QUERY_SPEAKER_URL = "/api/open/data/query/speaker/EMS_QUERY_TO_MDM_JZ";
}
