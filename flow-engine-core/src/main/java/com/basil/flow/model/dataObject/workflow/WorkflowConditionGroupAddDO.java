package com.basil.flow.model.dataObject.workflow;

import lombok.Data;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import java.util.List;

/**
 * 条件组新增请求体
 */
@Data
public class WorkflowConditionGroupAddDO {

    /**
     * 父条件组编码（嵌套时使用）
     */
    private String parentGroupCode;

    /**
     * 逻辑类型：AND-且, OR-或, NOT-非
     */
    @NotBlank(message = "逻辑类型不能为空")
    private String logicType;

    /**
     * 条件组名称
     */
    private String groupName;

    /**
     * 条件组描述
     */
    private String description;

    /**
     * 是否隐式组
     */
    private Boolean isImplicit;

    /**
     * 排序号
     */
    private Integer sortOrder;

    /**
     * 条件项列表
     */
    @Valid
    private List<WorkflowConditionItemAddDO> itemList;

    /**
     * 子条件组列表（嵌套）
     */
    @Valid
    private List<WorkflowConditionGroupAddDO> childGroups;
}
