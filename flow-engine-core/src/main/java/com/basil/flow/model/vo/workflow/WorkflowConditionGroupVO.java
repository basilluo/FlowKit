package com.basil.flow.model.vo.workflow;

import lombok.Data;
import lombok.experimental.Accessors;

import java.util.List;

/**
 * 条件组VO
 */
@Data
@Accessors(chain = true)
public class WorkflowConditionGroupVO {

    /**
     * 条件组编码
     */
    private String groupCode;

    /**
     * 父条件组编码
     */
    private String parentGroupCode;

    /**
     * 逻辑类型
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
    private List<WorkflowConditionItemVO> itemList;

    /**
     * 子条件组列表
     */
    private List<WorkflowConditionGroupVO> childGroups;
}
