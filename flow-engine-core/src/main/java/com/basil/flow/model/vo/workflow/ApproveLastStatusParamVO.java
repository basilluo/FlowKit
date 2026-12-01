package com.basil.flow.model.vo.workflow;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.util.Date;

/**
 * @Author luole
 * description:
 */
@Data
public class ApproveLastStatusParamVO {

    /**
     * 工作流实例编码
     */
    private String workflowInstanceCode;

    /**
     * 删除标识
     */
    private Integer deletedFlag;

    /**
     * 工作流状态
     */
    private Integer authStatus;


    /**
     * 审批事项编码
     */
    private String recipientCode;

    /**
     * 处理时间/抄送时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date approvalTime;
}
