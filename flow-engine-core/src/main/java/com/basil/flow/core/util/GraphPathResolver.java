package com.basil.flow.core.util;

import com.basil.flow.common.enums.WorkflowNodeTypeEnum;
import com.basil.flow.model.po.EmsWorkflowNodePO;
import com.basil.flow.model.po.EmsWorkflowTransitionPO;
import com.basil.flow.model.po.WorkflowConditionGroupPO;
import com.basil.flow.model.po.WorkflowNodeBranchPO;
import lombok.extern.slf4j.Slf4j;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 图结构路径解析器 — 沿 transition 遍历流程定义图，预解析条件分支逻辑节点，
 * 返回确定的审批节点路径。
 *
 * 核心设计：
 * 1. 条件分支逻辑节点（LOGIC类型）包含多个分支（if/elif/else）
 * 2. 每个分支关联一个条件组，按 sortOrder 顺序评估
 * 3. 第一个满足条件的分支决定下一个节点
 * 4. 若无条件满足，走 else 分支（兜底）
 */
@Slf4j
public class GraphPathResolver {

    /**
     * 分支类型常量
     */
    public static final String BRANCH_TYPE_ELSE = "ELSE";

    /**
     * 沿图遍历，预解析条件分支逻辑节点，返回确定的审批节点路径。
     *
     * @param allNodes         所有流程节点
     * @param allTransitions   所有流转连线
     * @param nodeBranchMap    节点分支映射（nodeCode -> 分支列表，已按 sortOrder 排序）
     * @param conditionGroupMap 条件组映射（groupCode -> 条件组）
     * @param conditionEvaluator 条件评估器
     * @param conditionContext   条件评估上下文
     * @return 解析后的节点路径（不含 LOGIC 节点），按遍历顺序
     */
    public static List<EmsWorkflowNodePO> resolvePath(
            List<EmsWorkflowNodePO> allNodes,
            List<EmsWorkflowTransitionPO> allTransitions,
            Map<String, List<WorkflowNodeBranchPO>> nodeBranchMap,
            Map<String, WorkflowConditionGroupPO> conditionGroupMap,
            ConditionEvaluator conditionEvaluator,
            ConditionEvaluator.ConditionContext conditionContext) {

        List<EmsWorkflowNodePO> path = new ArrayList<>();
        Set<String> visitedNodes = new HashSet<>();

        EmsWorkflowNodePO startNode = findStartNode(allNodes);
        if (startNode == null) {
            log.warn("流程无开始节点");
            return path;
        }

        String currentNodeCode = startNode.getWorkflowNodeCode();
        while (currentNodeCode != null) {
            // 循环检测
            if (!visitedNodes.add(currentNodeCode)) {
                log.warn("路径解析检测到循环: nodeCode={}", currentNodeCode);
                break;
            }

            EmsWorkflowNodePO currentNode = findNodeByCode(allNodes, currentNodeCode);
            if (currentNode == null) {
                log.warn("未找到节点: nodeCode={}", currentNodeCode);
                break;
            }

            // LOGIC 节点不加入路径，直接穿透处理
            if (WorkflowNodeTypeEnum.LOGIC.getCode().equals(currentNode.getNodeType())) {
                currentNodeCode = resolveLogicNode(
                        currentNode, allNodes, allTransitions, nodeBranchMap,
                        conditionGroupMap, conditionEvaluator, conditionContext);
                continue;
            }

            // 普通节点加入路径
            path.add(currentNode);

            // 获取下一个节点
            List<EmsWorkflowTransitionPO> outgoing = getOrderedOutgoing(allTransitions, currentNodeCode);
            if (outgoing.isEmpty()) {
                break;
            }
            currentNodeCode = outgoing.get(0).getToNodeCode();
        }

        return path;
    }

    /**
     * 解析条件分支逻辑节点，评估分支条件，返回下一个节点编码
     *
     * @param logicNode          逻辑节点
     * @param allNodes           所有节点
     * @param allTransitions     所有连线
     * @param nodeBranchMap      节点分支映射
     * @param conditionGroupMap  条件组映射
     * @param conditionEvaluator 条件评估器
     * @param conditionContext   条件评估上下文
     * @return 下一个节点编码
     */
    public static String resolveLogicNode(
            EmsWorkflowNodePO logicNode,
            List<EmsWorkflowNodePO> allNodes,
            List<EmsWorkflowTransitionPO> allTransitions,
            Map<String, List<WorkflowNodeBranchPO>> nodeBranchMap,
            Map<String, WorkflowConditionGroupPO> conditionGroupMap,
            ConditionEvaluator conditionEvaluator,
            ConditionEvaluator.ConditionContext conditionContext) {

        String nodeCode = logicNode.getWorkflowNodeCode();
        List<WorkflowNodeBranchPO> branches = nodeBranchMap.getOrDefault(nodeCode, Collections.emptyList());

        if (branches.isEmpty()) {
            log.warn("逻辑节点无分支定义: nodeCode={}", nodeCode);
            // 无分支时，走默认出边
            return getDefaultTransitionTarget(nodeCode, allTransitions);
        }

        // 按 sortOrder 评估条件分支
        WorkflowNodeBranchPO elseBranch = null;
        for (WorkflowNodeBranchPO branch : branches) {
            // 记录 else 分支
            if (BRANCH_TYPE_ELSE.equals(branch.getBranchType())) {
                elseBranch = branch;
                continue;
            }

            // 评估条件分支
            String groupCode = branch.getConditionGroupCode();
            if (groupCode == null || groupCode.isEmpty()) {
                log.debug("分支无条件组，跳过: branchCode={}", branch.getBranchNodeCode());
                continue;
            }

            WorkflowConditionGroupPO conditionGroup = conditionGroupMap.get(groupCode);
            if (conditionGroup == null) {
                log.warn("条件组不存在: groupCode={}", groupCode);
                continue;
            }

            // 评估条件组
            boolean matched = conditionEvaluator.evaluateGroup(conditionGroup, conditionContext);
            if (matched) {
                log.info("条件分支匹配: nodeCode={}, branchCode={}, targetNodeCode={}",
                        nodeCode, branch.getBranchNodeCode(), branch.getTargetNodeCode());
                return branch.getTargetNodeCode();
            }
        }

        // 所有条件分支都不满足，走 else 分支
        if (elseBranch != null) {
            log.info("走兜底分支: nodeCode={}, targetNodeCode={}",
                    nodeCode, elseBranch.getTargetNodeCode());
            return elseBranch.getTargetNodeCode();
        }

        // 无 else 分支，走默认出边
        log.warn("逻辑节点无匹配分支且无兜底分支: nodeCode={}", nodeCode);
        return getDefaultTransitionTarget(nodeCode, allTransitions);
    }

    /**
     * 获取节点的默认出边目标
     */
    private static String getDefaultTransitionTarget(String nodeCode, List<EmsWorkflowTransitionPO> allTransitions) {
        List<EmsWorkflowTransitionPO> outgoing = getOrderedOutgoing(allTransitions, nodeCode);
        if (outgoing.isEmpty()) {
            return null;
        }
        return outgoing.get(0).getToNodeCode();
    }

    // ==================== 排序工具 ====================

    /**
     * 获取节点的出向边，按优先级排序
     */
    public static List<EmsWorkflowTransitionPO> getOrderedOutgoing(
            List<EmsWorkflowTransitionPO> allTransitions, String nodeCode) {
        return allTransitions.stream()
                .filter(t -> nodeCode.equals(t.getFromNodeCode()))
                .sorted((a, b) -> {
                    int pa = a.getPriority() != null ? a.getPriority() : 0;
                    int pb = b.getPriority() != null ? b.getPriority() : 0;
                    return Integer.compare(pa, pb);
                })
                .collect(Collectors.toList());
    }

    // ==================== 内部工具 ====================

    private static EmsWorkflowNodePO findStartNode(List<EmsWorkflowNodePO> allNodes) {
        return allNodes.stream()
                .filter(n -> WorkflowNodeTypeEnum.START.getCode().equals(n.getNodeType()))
                .findFirst().orElse(null);
    }

    private static EmsWorkflowNodePO findNodeByCode(List<EmsWorkflowNodePO> nodes, String code) {
        return nodes.stream()
                .filter(n -> code.equals(n.getWorkflowNodeCode()))
                .findFirst().orElse(null);
    }
}
