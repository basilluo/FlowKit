package com.basil.flow.api.dto;

import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 流程任务 DTO — SDK 对外传输对象
 */
@Data
public class FlowTaskDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 任务ID
     */
    private Long id;

    /**
     * 任务名称
     */
    private String taskName;

    /**
     * 业务类型
     */
    private String businessType;

    /**
     * 业务主键
     */
    private String businessKey;

    /**
     * 任务状态
     */
    private Integer status;

    /**
     * 创建时间
     */
    private Date createTime;
}
