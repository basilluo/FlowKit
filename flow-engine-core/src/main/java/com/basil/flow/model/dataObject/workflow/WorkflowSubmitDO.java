package com.basil.flow.model.dataObject.workflow;

import com.basil.flow.common.enums.BusinessTypeEnum;
import lombok.Data;

/**
 * @Author luole
 * description:
 */
@Data
public class WorkflowSubmitDO {
    /**
     * 提交人编码
     */
    private String submitter;
    /**
     * 协会编码
     */
    private String associationCode;
    /**
     * 业务编码
     */
    private String businessCode;
    /**
     * 业务类型
     *
     * @see BusinessTypeEnum
     */
    private String businessType;
    /**
     * 省市公司code
     */
    private String companyCode;
    /**
     * 业务单据快照
     */
    private String businessSnapshot;
}
