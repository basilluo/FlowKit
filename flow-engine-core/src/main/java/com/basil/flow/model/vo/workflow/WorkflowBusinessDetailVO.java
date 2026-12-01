package com.basil.flow.model.vo.workflow;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.util.Date;
import java.util.List;

/**
 * @Author luole
 * description:
 */
@Data
public class WorkflowBusinessDetailVO {
    /**
     * 提交人
     */
    private String submitUser;
    /**
     * 提交人工号
     * */
    private String submitEmployeeId;
    /**
     * 提交时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date submitTime;
    /**
     * 现在审批状态 0：已提交； 1：处理中；-1已驳回；9：已通过
     */
    private Integer workflowInstanceStatus;
    /**
     * 审批实例code
     */
    private String workflowInstanceCode;
    /**
     * 业务类型
     */
    private String businessType;
    /**
     * 业务单号
     */
    private String businessCode;
    /**
     * 业务单据详情(JSON)
     */
    private String businessDocDetail;
    /**
     * 实例运行描述
     */
    private String workflowInstanceDesc;
    /**
     * 审批记录
     */
    private List<WorkflowRecordNodeVO> workflowRecordNodeVOList;
}
