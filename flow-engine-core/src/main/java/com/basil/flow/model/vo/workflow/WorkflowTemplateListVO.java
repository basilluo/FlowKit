package com.basil.flow.model.vo.workflow;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import lombok.experimental.Accessors;

import java.util.Date;

/**
 * 审批流程模板列表项 VO
 *
 * @author luole
 */
@Data
@Accessors(chain = true)
public class WorkflowTemplateListVO {

    /**
     * 流程编码
     */
    private String workflowCode;

    /**
     * 流程名称
     */
    private String workflowName;

    /**
     * 是否默认审批流
     */
    private Boolean isDefault;

    /**
     * 状态 1=启用 0=禁用
     */
    private Integer status;

    /**
     * 引擎类型 0=序列号驱动 1=图驱动
     */
    private Integer engineType;

    /**
     * 描述
     */
    private String description;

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
