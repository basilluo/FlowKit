package com.basil.flow.model.dataObject.workflow;

import lombok.Data;
import org.hibernate.validator.constraints.Length;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * 图引擎流程节点新增请求体
 *
 * @author luole
 */
@Data
public class GraphWorkflowNodeAddDO {

    /**
     * 前端节点ID（用于关联连线）
     */
    private String nodeId;

    /**
     * 节点名称
     */
    @NotBlank(message = "节点名称不能为空")
    @Length(max = 50, message = "节点名称不超过50个字")
    private String workflowNodeName;

    /**
     * 节点类型 0=审批 1=抄送 2=条件分支逻辑 3=开始 4=结束
     */
    @NotNull(message = "节点类型不能为空")
    private Integer nodeType;

    /**
     * 审批方式 1=或签 2=会签
     */
    private Integer approvalMethod;

    /**
     * 接收类型 1=人工审批 2=自动通过
     */
    private Integer recipientType;

    /**
     * 节点接收者规则列表
     */
    @Valid
    private List<WorkflowNodeRecipientAddDO> recipientList;

    /**
     * 画布布局信息（JSON字符串，包含位置等）
     */
    private String layout;

    /**
     * 条件分支配置（仅条件分支节点使用）
     */
    @Valid
    private List<GraphNodeBranchAddDO> branches;

    /**
     * 节点事件配置列表
     */
    @Valid
    private List<GraphWorkflowNodeEventAddDO> eventList;
}
