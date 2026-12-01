package com.basil.flow.model.dataObject.workflow;

import lombok.Data;
import org.hibernate.validator.constraints.Length;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * 图引擎流程模板编辑请求体
 *
 * @author luole
 */
@Data
public class GraphWorkflowTemplateEditDO {

    /**
     * 流程编码
     */
    @NotBlank(message = "流程编码不能为空")
    private String workflowCode;

    /**
     * 流程名称
     */
    @NotBlank(message = "流程名称不能为空")
    @Length(max = 50, message = "流程名称不超过50个字")
    private String workflowName;

    /**
     * 描述
     */
    @Length(max = 500, message = "描述不超过500个字")
    private String description;

    /**
     * 状态 1=启用 0=禁用
     */
    @NotNull(message = "状态不能为空")
    private Integer status;

    /**
     * 节点列表
     */
    @NotEmpty(message = "节点列表不能为空")
    @Valid
    private List<GraphWorkflowNodeAddDO> nodeList;

    /**
     * 连线列表
     */
    @Valid
    private List<GraphWorkflowEdgeAddDO> edgeList;
}
