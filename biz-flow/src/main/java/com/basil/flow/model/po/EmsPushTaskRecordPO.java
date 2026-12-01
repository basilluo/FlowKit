package com.basil.flow.model.po;

import com.baomidou.mybatisplus.annotation.TableName;

import com.basil.flow.common.base.model.BasePO;
import lombok.Data;

import java.io.Serializable;

/**
 * <p>
 * 审批记录推送记录
 * </p>
 *
 * @author
 * @since 2026-05-08
 */
@TableName("t_ems_push_task_record")
@Data
public class EmsPushTaskRecordPO extends BasePO implements Serializable {


    private static final long serialVersionUID = 3628219595135025650L;
    /**
     * 任务唯一编码
     */
    private String taskCode;

    /**
     * 工作流实例编码
     */
    private String workflowInstanceCode;

    /**
     * 渠道
     */
    private String channelCode;

    /**
     * 请求参数
     */
    private String reqParam;

    /**
     * 返回参数
     */
    private String respParam;

    /**
     * 0-失败，1-成功
     */
    private Integer success;
}
