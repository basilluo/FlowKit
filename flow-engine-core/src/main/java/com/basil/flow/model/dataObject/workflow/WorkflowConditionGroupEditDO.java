package com.basil.flow.model.dataObject.workflow;

import lombok.Data;

import javax.validation.Valid;
import java.util.List;

/**
 * 条件组编辑请求体
 */
@Data
public class WorkflowConditionGroupEditDO {

    /**
     * 条件组编码（编辑时使用）
     */
    private String groupCode;

    /**
     * 父条件组编码
     */
    private String parentGroupCode;

    /**
     * 逻辑类型：AND/OR/NOT
     */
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
    private List<WorkflowConditionItemEditDO> itemList;

    /**
     * 子条件组列表
     */
    @Valid
    private List<WorkflowConditionGroupEditDO> childGroups;
}
