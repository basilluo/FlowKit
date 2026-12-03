package com.basil.flow.model.dataObject.workflow;

import lombok.Data;
import org.hibernate.validator.constraints.Length;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * 新增审批流程模板请求体
 *
 * @author luole
 */
@Data
public class WorkflowTemplateAddDO {

    /**
     * 流程名称
     */
    @NotBlank(message = "流程名称不能为空")
    @Length(max = 50, message = "流程名称不超过50个字")
    private String workflowName;

    /**
     * 是否默认审批流
     */
    @NotNull(message = "是否默认不能为空")
    private Boolean isDefault;

    /**
     * 状态 1=启用 0=禁用
     */
    @NotNull(message = "状态不能为空")
    private Integer status;

    /**
     * 描述
     */
    @Length(max = 500, message = "描述不超过500个字")
    private String description;

    /**
     * 引擎类型 0=序列号驱动 1=图驱动
     */
    @NotNull(message = "引擎类型不能为空")
    private Integer engineType;

    /**
     * 节点列表
     */
    @NotEmpty(message = "节点列表不能为空")
    @Valid
    private List<WorkflowNodeAddDO> nodeList;
}
