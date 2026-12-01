package com.basil.flow.model.dataObject.workflow;

import com.basil.flow.common.enums.BusinessTypeEnum;
import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * 审批流分配规则条目
 * <p>
 * 可嵌套在 WorkflowTemplateAddDO/EditDO 中使用，
 * 也可作为 WorkflowDistributeBatchSaveDO.distributeList 的元素。
 *
 * @author luole
 */
@Data
public class WorkflowDistributeUpdateDO {

    /**
     * 分配编码（修改时必传，新增时为空）
     */
    @NotBlank(message = "分配编码不能为空")
    private String distributeCode;

    /**
     * 业务类型
     *
     * @see BusinessTypeEnum
     */
    @NotBlank(message = "业务类型不能为空")
    private String businessType;
    /**
     * 流程编码（必填）
     */
    @NotBlank(message = "流程编码不能为空")
    private String workflowCode;

    /**
     * 省公司（协会）编码
     */
    @NotBlank(message = "组织编码不能为空")
    private String organizationCode;

    /**
     * 是否启用
     */
    private Boolean isEnabled;
}
