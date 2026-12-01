package com.basil.flow.model.po;

import com.baomidou.mybatisplus.annotation.TableName;
import com.basil.flow.common.base.model.BasePO;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * <p>
 * 审批推送任务表
 * </p>
 *
 * @author
 * @since 2026-05-08
 */
@TableName("t_ems_push_task")
@Data
public class EmsPushTaskPO extends BasePO implements Serializable {


    private static final long serialVersionUID = -615782963978706928L;

    /**
     * 任务唯一编码
     */
    private String taskCode;

    /**
     * 工作流实例编码
     */
    private String workflowInstanceCode;

    /**
     * 推送渠道
     */
    private String channelCode;

    /**
     * 推送开始时间
     */
    private Date pushSubmitTime;

    /**
     * 推送成功时间
     */
    private Date pushSuccessTime;

    /**
     * 下次推送时间
     */
    private Date nextPushTime;

    /**
     * 推送次数
     */
    private Integer pushNum;

    /**
     * 错误信息
     */
    private String errorMsg;

    /**
     * 推送类型，0-待办，2-已办，4-完结，8-抄送
     */
    private Integer pushType;

    /**
     * 提交人账户
     */
    private String submitterAccountCode;

    /**
     * 接收人账户
     */
    private String receiverAccountCode;

    /**
     * 推送状态，0：待推送，1：推送中，2：推送成功，3：推送失败
     */
    private Integer pushStatus;

    /**
     * 类型，push-推送消息，del-删除消息
     */
    private String type;

    /**
     * web端跳转地址
     */
    private String pcUrl;

    /**
     * 移动端端跳转地址
     */
    private String appUrl;

    /**
     * 0-未关闭，1-已关闭
     */
    private Integer isClosed;

    /**
     * 推送标题
     */
    private String title;

    /**
     * audit:审批，submitter:提交人处理通知
     */
    private String pushDealType;
}
