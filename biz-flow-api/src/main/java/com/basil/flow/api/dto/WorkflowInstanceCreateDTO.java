package com.basil.flow.api.dto;

import lombok.Data;

import java.io.Serializable;

/**
 * 创建工作流实例请求 DTO
 */
@Data
public class WorkflowInstanceCreateDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 流程定义编码（可选，不传则按 businessType 自动查找默认流程） */
    private String workflowCode;

    /** 公司编码 */
    private String companyCode;

    /** 提交人账户编码 */
    private String submitUserCode;

    /** 业务单据编码 */
    private String businessCode;

    /** 业务类型 */
    private String businessType;

    /** 业务单据快照（JSON 字符串） */
    private String businessSnapshot;
}
