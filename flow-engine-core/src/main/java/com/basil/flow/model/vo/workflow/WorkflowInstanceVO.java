package com.basil.flow.model.vo.workflow;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.basil.flow.model.SimpleAccount;
import lombok.Data;

import java.util.Date;
import java.util.List;

@Data
public class WorkflowInstanceVO {
    /**
     * 流程实例code
     */
    private String workflowInstanceCode;
    /**
     * 流程名称
     */
    private String workflowName;
    /**
     * 流程类型
     *
     */
    private String workflowType;
    /**
     * 业务类型
     *
     */
    private String businessType;
    /**
     * 发起时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date submitTime;
    /**
     * 发起人
     */
    private String submitUserName;
    /**
     * 发起人Code
     */
    private String submitUserCode;
    /**
     * 当前状态
     *
     */
    private Integer workflowInstanceStatus;
    /**
     * 当前节点编码
     *
     */
    private String workflowInstanceNodeCode;
    /**
     * 当前处理人
     */
    private List<SimpleAccount> currentDealUser;
    /**
     * 等待时间 格式 XX天XX小时XX分
     */
    private String waitTime;
}
