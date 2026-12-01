package com.basil.flow.service;

import com.basil.flow.model.po.WorkflowConditionGroupPO;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * <p>
 * 工作流条件组表（支持嵌套） 服务类
 * </p>
 *
 * @author
 * @since 2026-11-18
 */
public interface WorkflowConditionGroupService extends IService<WorkflowConditionGroupPO> {

    /**
     * 获取节点的顶层条件组
     *
     * @param nodeCode 节点编码
     * @return 顶层条件组列表
     */
    List<WorkflowConditionGroupPO> getTopGroupsByNodeCode(String nodeCode);

    /**
     * 获取连线的顶层条件组
     *
     * @param transitionId 连线ID
     * @return 顶层条件组列表
     */
    List<WorkflowConditionGroupPO> getTopGroupsByTransitionId(Long transitionId);

    /**
     * 获取父条件组的子条件组
     *
     * @param parentGroupCode 父条件组编码
     * @return 子条件组列表
     */
    List<WorkflowConditionGroupPO> getChildGroupsByParentCode(String parentGroupCode);

    /**
     * 获取工作流的所有条件组
     *
     * @param workflowCode 工作流编码
     * @return 条件组列表
     */
    List<WorkflowConditionGroupPO> getGroupsByWorkflowCode(String workflowCode);

    /**
     * 根据编码获取条件组
     *
     * @param groupCode 条件组编码
     * @return 条件组
     */
    WorkflowConditionGroupPO getByGroupCode(String groupCode);

    /**
     * 创建或获取隐式条件组（单条件场景）
     *
     * @param workflowCode 工作流编码
     * @param nodeCode     节点编码（可为空）
     * @param transitionId 连线ID（可为空）
     * @return 隐式条件组
     */
    WorkflowConditionGroupPO getOrCreateImplicitGroup(String workflowCode, String nodeCode, Long transitionId);

    List<WorkflowConditionGroupPO> getTopGroupsByNodeCodeList(List<String> nodeCodeList);
}
