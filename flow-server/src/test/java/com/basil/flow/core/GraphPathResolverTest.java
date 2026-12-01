package com.basil.flow.core;

import com.basil.flow.core.util.ConditionEvaluator;
import com.basil.flow.core.util.GraphPathResolver;
import com.basil.flow.model.po.EmsWorkflowNodePO;
import com.basil.flow.model.po.EmsWorkflowTransitionPO;
import com.basil.flow.model.po.WorkflowConditionGroupPO;
import com.basil.flow.model.po.WorkflowNodeBranchPO;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

/**
 * GraphPathResolver 单元测试
 *
 * 测试场景覆盖：
 * - 条件分支逻辑节点路由（if/elif/else）
 * - 无条件分支时的默认选择
 * - 分支 sortOrder 顺序评估
 * - else 兜底分支
 * - LOGIC 节点穿透
 */
class GraphPathResolverTest {

    // ==================== 辅助构造方法 ====================

    private static EmsWorkflowNodePO node(String code, int nodeType, int serialNum) {
        EmsWorkflowNodePO n = new EmsWorkflowNodePO();
        n.setWorkflowNodeCode(code);
        n.setNodeType(nodeType);
        n.setSerialNum(serialNum);
        return n;
    }

    private static EmsWorkflowTransitionPO edge(String from, String to, Integer priority) {
        EmsWorkflowTransitionPO t = new EmsWorkflowTransitionPO();
        t.setFromNodeCode(from);
        t.setToNodeCode(to);
        t.setPriority(priority);
        return t;
    }

    private static EmsWorkflowTransitionPO edge(String from, String to) {
        return edge(from, to, 0);
    }

    private static WorkflowNodeBranchPO branch(String nodeCode, String branchCode, String branchType,
                                                String conditionGroupCode, String targetNodeCode, int sortOrder) {
        WorkflowNodeBranchPO b = new WorkflowNodeBranchPO();
        b.setWorkflowNodeCode(nodeCode);
        b.setBranchNodeCode(branchCode);
        b.setBranchType(branchType);
        b.setConditionGroupCode(conditionGroupCode);
        b.setTargetNodeCode(targetNodeCode);
        b.setSortOrder(sortOrder);
        b.setEnabled(true);
        return b;
    }

    private static WorkflowConditionGroupPO conditionGroup(String groupCode, boolean enabled) {
        WorkflowConditionGroupPO g = new WorkflowConditionGroupPO();
        g.setGroupCode(groupCode);
        g.setEnabled(enabled);
        return g;
    }

    @SafeVarargs
    private static <T> List<T> list(T... items) {
        return new ArrayList<>(Arrays.asList(items));
    }

    private static List<String> codes(List<EmsWorkflowNodePO> path) {
        return path.stream().map(EmsWorkflowNodePO::getWorkflowNodeCode).collect(Collectors.toList());
    }

    /**
     * 模拟 ConditionEvaluator，根据 groupCode 前缀判断条件是否满足
     * groupCode 格式：condition_<result>，如 condition_true, condition_false
     */
    private static ConditionEvaluator mockConditionEvaluator(String expectedSnapshot) {
        return new ConditionEvaluator() {
            @Override
            public boolean evaluateGroup(WorkflowConditionGroupPO group, ConditionContext context) {
                if (group == null || !Boolean.TRUE.equals(group.getEnabled())) {
                    return true;
                }
                String groupCode = group.getGroupCode();
                // 简单的模拟逻辑：groupCode 以 "_true" 结尾返回 true，以 "_false" 结尾返回 false
                if (groupCode.endsWith("_true")) {
                    return true;
                } else if (groupCode.endsWith("_false")) {
                    return false;
                }
                // 默认返回 true
                return true;
            }
        };
    }

    // ==================== 测试场景：条件分支路由 ====================

    @Test
    void resolvePath_ifConditionTrue_shouldTakeIfBranch() {
        List<EmsWorkflowNodePO> nodes = list(
                node("START", 3, 1), node("APPROVAL", 0, 2),
                node("LOGIC", 2, 3), node("AUTO_PASS", 0, 4),
                node("GM", 0, 5), node("END", 4, 6)
        );
        List<EmsWorkflowTransitionPO> transitions = list(
                edge("START", "APPROVAL"),
                edge("APPROVAL", "LOGIC"),
                edge("AUTO_PASS", "END"),
                edge("GM", "END")
        );

        // LOGIC 节点的分支定义
        List<WorkflowNodeBranchPO> branches = list(
                branch("LOGIC", "if", "CONDITION", "amount_low_true", "AUTO_PASS", 1),
                branch("LOGIC", "else", "ELSE", null, "GM", 999)
        );
        Map<String, List<WorkflowNodeBranchPO>> nodeBranchMap = new HashMap<>();
        nodeBranchMap.put("LOGIC", branches);

        Map<String, WorkflowConditionGroupPO> conditionGroupMap = new HashMap<>();
        conditionGroupMap.put("amount_low_true", conditionGroup("amount_low_true", true));

        ConditionEvaluator evaluator = mockConditionEvaluator("{\"amount\":3000}");
        ConditionEvaluator.ConditionContext context = new ConditionEvaluator.ConditionContext();
        context.setBusinessSnapshot("{\"amount\":3000}");

        List<EmsWorkflowNodePO> path = GraphPathResolver.resolvePath(
                nodes, transitions, nodeBranchMap, conditionGroupMap, evaluator, context);

        assertEquals(list("START", "APPROVAL", "AUTO_PASS", "END"), codes(path));
    }

    @Test
    void resolvePath_ifConditionFalse_shouldTakeElseBranch() {
        List<EmsWorkflowNodePO> nodes = list(
                node("START", 3, 1), node("APPROVAL", 0, 2),
                node("LOGIC", 2, 3), node("AUTO_PASS", 0, 4),
                node("GM", 0, 5), node("END", 4, 6)
        );
        List<EmsWorkflowTransitionPO> transitions = list(
                edge("START", "APPROVAL"),
                edge("APPROVAL", "LOGIC"),
                edge("AUTO_PASS", "END"),
                edge("GM", "END")
        );

        // LOGIC 节点的分支定义 - if 条件不满足
        List<WorkflowNodeBranchPO> branches = list(
                branch("LOGIC", "if", "CONDITION", "amount_low_false", "AUTO_PASS", 1),
                branch("LOGIC", "else", "ELSE", null, "GM", 999)
        );
        Map<String, List<WorkflowNodeBranchPO>> nodeBranchMap = new HashMap<>();
        nodeBranchMap.put("LOGIC", branches);

        Map<String, WorkflowConditionGroupPO> conditionGroupMap = new HashMap<>();
        conditionGroupMap.put("amount_low_false", conditionGroup("amount_low_false", true));

        ConditionEvaluator evaluator = mockConditionEvaluator("{\"amount\":10000}");
        ConditionEvaluator.ConditionContext context = new ConditionEvaluator.ConditionContext();
        context.setBusinessSnapshot("{\"amount\":10000}");

        List<EmsWorkflowNodePO> path = GraphPathResolver.resolvePath(
                nodes, transitions, nodeBranchMap, conditionGroupMap, evaluator, context);

        assertEquals(list("START", "APPROVAL", "GM", "END"), codes(path));
    }

    @Test
    void resolvePath_multipleElif_shouldEvaluateInOrder() {
        List<EmsWorkflowNodePO> nodes = list(
                node("START", 3, 1), node("LOGIC", 2, 2),
                node("BRANCH_A", 0, 3), node("BRANCH_B", 0, 4),
                node("BRANCH_C", 0, 5), node("END", 4, 6)
        );
        List<EmsWorkflowTransitionPO> transitions = list(
                edge("START", "LOGIC"),
                edge("BRANCH_A", "END"),
                edge("BRANCH_B", "END"),
                edge("BRANCH_C", "END")
        );

        // LOGIC 节点有多个 elif 分支
        List<WorkflowNodeBranchPO> branches = list(
                branch("LOGIC", "if", "CONDITION", "cond1_false", "BRANCH_A", 1),
                branch("LOGIC", "elif_1", "CONDITION", "cond2_true", "BRANCH_B", 2),
                branch("LOGIC", "elif_2", "CONDITION", "cond3_true", "BRANCH_C", 3),
                branch("LOGIC", "else", "ELSE", null, "END", 999)
        );
        Map<String, List<WorkflowNodeBranchPO>> nodeBranchMap = new HashMap<>();
        nodeBranchMap.put("LOGIC", branches);

        Map<String, WorkflowConditionGroupPO> conditionGroupMap = new HashMap<>();
        conditionGroupMap.put("cond1_false", conditionGroup("cond1_false", true));
        conditionGroupMap.put("cond2_true", conditionGroup("cond2_true", true));
        conditionGroupMap.put("cond3_true", conditionGroup("cond3_true", true));

        ConditionEvaluator evaluator = mockConditionEvaluator("{}");
        ConditionEvaluator.ConditionContext context = new ConditionEvaluator.ConditionContext();

        List<EmsWorkflowNodePO> path = GraphPathResolver.resolvePath(
                nodes, transitions, nodeBranchMap, conditionGroupMap, evaluator, context);

        // 应该走 elif_1 (BRANCH_B)，因为 cond1 为 false，cond2 为 true
        assertEquals(list("START", "BRANCH_B", "END"), codes(path));
    }

    @Test
    void resolvePath_noMatchingCondition_shouldUseElseBranch() {
        List<EmsWorkflowNodePO> nodes = list(
                node("START", 3, 1), node("LOGIC", 2, 2),
                node("SPECIAL", 0, 3), node("DEFAULT", 0, 4), node("END", 4, 5)
        );
        List<EmsWorkflowTransitionPO> transitions = list(
                edge("START", "LOGIC"),
                edge("SPECIAL", "END"),
                edge("DEFAULT", "END")
        );

        // 所有条件都不满足，应该走 else
        List<WorkflowNodeBranchPO> branches = list(
                branch("LOGIC", "if", "CONDITION", "cond1_false", "SPECIAL", 1),
                branch("LOGIC", "else", "ELSE", null, "DEFAULT", 999)
        );
        Map<String, List<WorkflowNodeBranchPO>> nodeBranchMap = new HashMap<>();
        nodeBranchMap.put("LOGIC", branches);

        Map<String, WorkflowConditionGroupPO> conditionGroupMap = new HashMap<>();
        conditionGroupMap.put("cond1_false", conditionGroup("cond1_false", true));

        ConditionEvaluator evaluator = mockConditionEvaluator("{}");
        ConditionEvaluator.ConditionContext context = new ConditionEvaluator.ConditionContext();

        List<EmsWorkflowNodePO> path = GraphPathResolver.resolvePath(
                nodes, transitions, nodeBranchMap, conditionGroupMap, evaluator, context);

        assertEquals(list("START", "DEFAULT", "END"), codes(path));
    }

    @Test
    void resolvePath_logicNodeWithoutBranches_shouldUseDefaultTransition() {
        List<EmsWorkflowNodePO> nodes = list(
                node("START", 3, 1), node("LOGIC", 2, 2),
                node("NEXT", 0, 3), node("END", 4, 4)
        );
        List<EmsWorkflowTransitionPO> transitions = list(
                edge("START", "LOGIC"),
                edge("LOGIC", "NEXT"),  // 默认出边
                edge("NEXT", "END")
        );

        // LOGIC 节点没有分支定义
        Map<String, List<WorkflowNodeBranchPO>> nodeBranchMap = new HashMap<>();
        Map<String, WorkflowConditionGroupPO> conditionGroupMap = new HashMap<>();

        ConditionEvaluator evaluator = mockConditionEvaluator("{}");
        ConditionEvaluator.ConditionContext context = new ConditionEvaluator.ConditionContext();

        List<EmsWorkflowNodePO> path = GraphPathResolver.resolvePath(
                nodes, transitions, nodeBranchMap, conditionGroupMap, evaluator, context);

        assertEquals(list("START", "NEXT", "END"), codes(path));
    }

    // ==================== 测试 getOrderedOutgoing ====================

    @Test
    void getOrderedOutgoing_shouldSortByPriorityAscending() {
        EmsWorkflowTransitionPO t1 = edge("A", "C", 3);
        EmsWorkflowTransitionPO t2 = edge("A", "B", 1);
        EmsWorkflowTransitionPO t3 = edge("A", "D", 2);

        List<EmsWorkflowTransitionPO> sorted = GraphPathResolver.getOrderedOutgoing(list(t1, t2, t3), "A");

        assertEquals(3, sorted.size());
        assertEquals("B", sorted.get(0).getToNodeCode());
        assertEquals("D", sorted.get(1).getToNodeCode());
        assertEquals("C", sorted.get(2).getToNodeCode());
    }

    @Test
    void getOrderedOutgoing_withNullPriority_shouldTreatAsZero() {
        EmsWorkflowTransitionPO t1 = edge("A", "B", null);
        EmsWorkflowTransitionPO t2 = edge("A", "C", 5);

        List<EmsWorkflowTransitionPO> sorted = GraphPathResolver.getOrderedOutgoing(list(t1, t2), "A");

        assertEquals("B", sorted.get(0).getToNodeCode());
        assertEquals("C", sorted.get(1).getToNodeCode());
    }

    // ==================== 测试 edge cases ====================

    @Test
    void resolvePath_noStartNode_shouldReturnEmpty() {
        List<EmsWorkflowNodePO> path = GraphPathResolver.resolvePath(
                list(node("A", 0, 1)),
                Collections.<EmsWorkflowTransitionPO>emptyList(),
                Collections.<String, List<WorkflowNodeBranchPO>>emptyMap(),
                Collections.<String, WorkflowConditionGroupPO>emptyMap(),
                mockConditionEvaluator("{}"),
                new ConditionEvaluator.ConditionContext()
        );
        assertTrue(path.isEmpty());
    }

    @Test
    void resolvePath_noOutgoingFromStart_shouldReturnJustStart() {
        List<EmsWorkflowNodePO> path = GraphPathResolver.resolvePath(
                list(node("START", 3, 1)),
                Collections.<EmsWorkflowTransitionPO>emptyList(),
                Collections.<String, List<WorkflowNodeBranchPO>>emptyMap(),
                Collections.<String, WorkflowConditionGroupPO>emptyMap(),
                mockConditionEvaluator("{}"),
                new ConditionEvaluator.ConditionContext()
        );
        assertEquals(list("START"), codes(path));
    }

    @Test
    void resolvePath_consecutiveLogicNodes_shouldResolveAll() {
        List<EmsWorkflowNodePO> nodes = list(
                node("START", 3, 1), node("LOGIC1", 2, 2),
                node("LOGIC2", 2, 3), node("FINAL", 0, 4),
                node("OTHER", 0, 5), node("END", 4, 6)
        );
        List<EmsWorkflowTransitionPO> transitions = list(
                edge("START", "LOGIC1"),
                edge("LOGIC1", "LOGIC2"),
                edge("FINAL", "END"),
                edge("OTHER", "END")
        );

        // LOGIC1 有分支指向 LOGIC2
        List<WorkflowNodeBranchPO> logic1Branches = list(
                branch("LOGIC1", "if", "CONDITION", "cond_true", "LOGIC2", 1)
        );
        // LOGIC2 有分支指向 FINAL
        List<WorkflowNodeBranchPO> logic2Branches = list(
                branch("LOGIC2", "if", "CONDITION", "cond_true", "FINAL", 1)
        );

        Map<String, List<WorkflowNodeBranchPO>> nodeBranchMap = new HashMap<>();
        nodeBranchMap.put("LOGIC1", logic1Branches);
        nodeBranchMap.put("LOGIC2", logic2Branches);

        Map<String, WorkflowConditionGroupPO> conditionGroupMap = new HashMap<>();
        conditionGroupMap.put("cond_true", conditionGroup("cond_true", true));

        ConditionEvaluator evaluator = mockConditionEvaluator("{}");
        ConditionEvaluator.ConditionContext context = new ConditionEvaluator.ConditionContext();

        List<EmsWorkflowNodePO> path = GraphPathResolver.resolvePath(
                nodes, transitions, nodeBranchMap, conditionGroupMap, evaluator, context);

        assertEquals(list("START", "FINAL", "END"), codes(path));
    }

    @Test
    void getOrderedOutgoing_shouldReturnEmptyForUnknownNode() {
        List<EmsWorkflowTransitionPO> result = GraphPathResolver.getOrderedOutgoing(
                list(edge("A", "B")), "UNKNOWN");
        assertTrue(result.isEmpty());
    }
}
