package com.basil.flow.model.vo.workflow;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import lombok.experimental.Accessors;

import java.util.Date;

/**
 * 审批流分配规则列表项 VO
 *
 * @author luole
 */
@Data
@Accessors(chain = true)
public class WorkflowDistributeListVO {

    /**
     * 分配规则编码
     */
    private String distributeCode;

    /**
     * 流程编码
     */
    private String workflowCode;

    /**
     * 流程名称（冗余方便列表展示）
     */
    private String workflowName;

    /**
     * 业务类型
     */
    private String businessType;

    /**
     * 省公司（协会）编码
     */
    private String organizationCode;

    /**
     * 是否启用 0:否 1:是
     */
    private Boolean isEnabled;

    /**
     * 创建人
     */
    private String creator;

    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date gmtCreate;

    /**
     * 修改时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date gmtModified;
}
