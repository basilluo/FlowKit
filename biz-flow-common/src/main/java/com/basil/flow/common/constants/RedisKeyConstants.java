package com.basil.flow.common.constants;

/**
 * @Author luole
 **/
public class RedisKeyConstants {

    /**
     * 登录/注册key
     * p0: 短信类型
     * p1: 平台类型
     * p2: 业务值
     */
    public static final String REGISTER_KEY_PREFIX = "all:%s:%s:%s";
    /**
     * 账号登录错误次数
     * p0:平台类型
     * p1:手机
     * p2:日期yyyy-mm-dd
     */
    public static final String LOGIN_ERROR_COUNT = "dengbao:login:error:count:%s:%s:%s";
    /**
     * 最近登录时间
     */
    public static final String REDIS_LAST_ACTIVE_TIME_KEY = "user:idle:%s:%s";

    /**
     * 用户操作维度分布式锁
     */
    public static final String USER_OPERATE_KEY = "ems.user:operate:";

    /**
     * 项目维度分布式锁
     */
    public static final String PROJECT_OPERATE_KEY = "ems.project:operate:";

    /**
     * 数据处理锁
     */
    public static final String DATA_DEAL_KEY = "ems:data:deal:";
    /**
     * 业务单据工作流提交分布式锁
     */
    public static final String WORKFLOW_SUBMIT_LOCK = "workflow:submit:lock:";


    /**
     * 结算单导入锁
     */
    public static final String SETTLEMENT_IMPORT_KEY = "ems:settlement:import:";

    /**
     * 讲者签约短信推送key
     */
    public static final String MEETING_SPEAKER_SIGN_NOTIFY_KEY = "ems.meeting.sign.notify:";

    /**
     * 讲者签约登录验证码key
     */
    public static final String MEETING_SPEAKER_SIGN_SMS_LOGIN_KEY = "ems.meeting.sign.sms.login:";

    /**
     * 讲者签约登录验证码失败次数
     */
    public static final String MEETING_SPEAKER_SIGN_SMS_LOGIN_FAIL_TIMES_KEY = "ems.meeting.sign.sms.login.fail.times:";

    /**
    * 讲者上传签署文件信息key
     * 每个key仅可使用一次，一天有效
     **/
    public static final String EMS_SPEAKER_UPLOAD_FILE = "ems.speaker.upload.file:";

    /**
     * 讲者签署接口校验key
     * 每个key仅可使用一次，一天有效
     **/
    public static final String EMS_SPEAKER_SIGN_KEY = "ems.speaker.sign:";

    public static final String WORKFLOW_INSTANCE_PUSH_LOCK = "ems:workflow:push:lock:";

    /**
     * 工作流模板操作分布式锁
     */
    public static final String WORKFLOW_TEMPLATE_OPERATE_KEY = "ems:workflow:template:operate:";

    /**
     * 活动暂存分布式锁
     */
    public static final String ACTIVITY_STASH_OPERATE_KEY = "ems:activity:stash:operate:";

    /**
     * 飞检暂存分布式锁
     */
    public static final String ACTIVITY_FLIGHT_STASH_OPERATE_KEY = "ems:activity:flight:stash:operate:";



}
