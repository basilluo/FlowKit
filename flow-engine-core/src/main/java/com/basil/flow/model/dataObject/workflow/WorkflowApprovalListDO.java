package com.basil.flow.model.dataObject.workflow;

import com.basil.flow.common.base.model.PageQuery;
import lombok.Data;

/**
 * @Author luole
 * description:
 */
@Data
public class WorkflowApprovalListDO extends PageQuery {
    /**
     * 当前机构编码
     */
    private String organizationCode;
    /**
     * 流程实例编码
     *
     */
    private String workflowInstanceCode;
    /**
     * 流程类型
     * create 创建 completed 完成 settlement 结算
     *
     */
    private String workflowType;
    /**
     * 提交人
     *
     */
    private String submitUserCode;
    /**
     * 提交时间从
     *
     */
    private String submitTimeStart;
    /**
     * 提交时间至
     *
     */
    private String submitTimeEnd;
    /**
     * 当前处理人
     *
     */
    private String currentApproveUserCode;

}

