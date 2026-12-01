package com.basil.flow.core;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.json.JSONUtil;
import com.basil.flow.common.util.AfterCommitExecutor;
import com.basil.flow.common.enums.SequenceEnum;
import com.basil.flow.common.enums.WorkflowNodeTypeEnum;
import com.basil.flow.common.enums.WorkflowStatusEnum;
import com.basil.flow.core.util.ConditionEvaluator;
import com.basil.flow.core.util.GraphPathResolver;
import com.basil.flow.mq.producer.FlowEngineMqProducer;
import com.basil.flow.model.WorkflowDTO;
import com.basil.flow.model.WorkflowNodeDTO;
import com.basil.flow.model.WorkflowNodeRecipientDTO;
import com.basil.flow.model.WorkflowSnapshotDTO;
import com.basil.flow.model.WorkflowTransitionDTO;
import com.basil.flow.model.po.EmsWorkflowInstanceNodeHierarchyPO;
import com.basil.flow.model.po.EmsWorkflowInstanceNodePO;
import com.basil.flow.model.po.EmsWorkflowInstancePO;
import com.basil.flow.model.po.EmsWorkflowNodePO;
import com.basil.flow.model.po.EmsWorkflowNodeRecipientPO;
import com.basil.flow.model.po.EmsWorkflowPO;
import com.basil.flow.model.po.EmsWorkflowTransitionPO;
import com.basil.flow.model.po.WorkflowConditionGroupPO;
import com.basil.flow.model.po.WorkflowNodeBranchPO;
import com.basil.flow.service.WorkflowConditionGroupService;
import com.basil.flow.service.WorkflowNodeBranchService;
import com.basil.flow.service.workflow.EmsWorkflowInstanceNodeHierarchyService;
import com.basil.flow.service.workflow.EmsWorkflowInstanceNodeRecipientService;
import com.basil.flow.service.workflow.EmsWorkflowInstanceNodeService;
import com.basil.flow.service.workflow.EmsWorkflowInstanceService;
import com.basil.flow.service.workflow.EmsWorkflowInstanceTokenService;
import com.basil.flow.service.workflow.EmsWorkflowNodeRecipientService;
import com.basil.flow.service.workflow.EmsWorkflowNodeService;
import com.basil.flow.service.workflow.EmsWorkflowTransitionService;
import com.basil.flow.common.redis.SequenceGenerator;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 图结构驱动流程引擎
 *
 * 核心设计：
 * 1. 条件分支逻辑节点（LOGIC类型）负责分支逻辑，每个节点可有多个分支（if/elif/else）
 * 2. createWorkflowInstance 时沿 transition 遍历流程定义图，
 *    遇到 LOGIC 节点评估其分支条件，确定唯一的运行路径
 * 3. 路径上的节点按遍历顺序分配 serialNum，运行时按 serialNum 线性推进
 * 4. 运行时通过 Token 追踪执行位置，推进方式与 SerialWorkflowEngine 一致
 */
@Slf4j
@Component
public class GraphWorkflowEngine extends AbstractWorkflowEngine {

    @Resource
    private EmsWorkflowNodeService workflowNodeService;
    @Resource
    private EmsWorkflowInstanceService workflowInstanceService;
    @Resource
    private EmsWorkflowNodeRecipientService workflowNodeRecipientService;
    @Resource
    private EmsWorkflowTransitionService workflowTransitionService;
    @Resource
    private EmsWorkflowInstanceTokenService workflowInstanceTokenService;
    @Resource
    private EmsWorkflowInstanceNodeHierarchyService nodeHierarchyService;
    @Resource
    private EmsWorkflowInstanceNodeService workflowInstanceNodeService;
    @Resource
    private EmsWorkflowInstanceNodeRecipientService nodeRecipientService;
    @Resource
    private SequenceGenerator sequenceGenerator;
    @Resource
    private AfterCommitExecutor afterCommitExecutor;
    @Resource
    private FlowEngineMqProducer flowEngineMqProducer;
    @Resource
    private WorkflowNodeBranchService workflowNodeBranchService;
    @Resource
    private WorkflowConditionGroupService conditionGroupService;
    @Resource
    private ConditionEvaluator conditionEvaluator;

    // ==================== 实例创建（预解析路径） ====================

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String createWorkflowInstance(EmsWorkflowPO workflowPO, String associationCode, String submitter,
                                          String businessCode, String businessType, String businessSnapshot) {
        log.info("GraphEngine-createWorkflowInstance: workflowCode={}, businessCode={}",
                workflowPO.getWorkflowCode(), businessCode);

        EmsWorkflowInstancePO instancePO = new EmsWorkflowInstancePO();
        String workflowInstanceCode = sequenceGenerator.getIncreaseSeq(SequenceEnum.WORKFLOW_INSTANCE);
        instancePO.setWorkflowInstanceCode(workflowInstanceCode);
        instancePO.setWorkflowCode(workflowPO.getWorkflowCode());
        instancePO.setAssociationCode(associationCode);
        instancePO.setBusinessCode(businessCode);
        instancePO.setBusinessType(businessType);
        instancePO.setSubmitUserCode(submitter);
        instancePO.setBeginTime(new Date());
        instancePO.setStatus(WorkflowStatusEnum.SUBMITTED.getCode());
        instancePO.setCreator(submitter);
        instancePO.setBusinessSnapshot(businessSnapshot);

        // 1. 加载完整流程定义
        List<EmsWorkflowNodePO> allNodes = workflowNodeService.getByWorkflowCode(workflowPO.getWorkflowCode());
        List<String> nodeCodeList = allNodes.stream()
                .map(EmsWorkflowNodePO::getWorkflowNodeCode).collect(Collectors.toList());
        List<EmsWorkflowNodeRecipientPO> recipientPOList = workflowNodeRecipientService.getByWorkflowNodeList(nodeCodeList);
        Map<String, List<EmsWorkflowNodeRecipientPO>> nodeRecipientMap = recipientPOList.stream()
                .collect(Collectors.groupingBy(EmsWorkflowNodeRecipientPO::getWorkflowNodeCode));
        List<EmsWorkflowTransitionPO> allTransitions = workflowTransitionService
                .getByWorkflowCode(workflowPO.getWorkflowCode());

        // 2. 加载所有 LOGIC 节点的分支定义
        List<EmsWorkflowNodePO> logicNodes = allNodes.stream()
                .filter(n -> WorkflowNodeTypeEnum.LOGIC.getCode().equals(n.getNodeType()))
                .collect(Collectors.toList());
        List<String> logicNodeCodes = logicNodes.stream()
                .map(EmsWorkflowNodePO::getWorkflowNodeCode).collect(Collectors.toList());
        List<WorkflowNodeBranchPO> allBranches = workflowNodeBranchService.getByWorkflowNodeCodes(logicNodeCodes);
        Map<String, List<WorkflowNodeBranchPO>> nodeBranchMap = allBranches.stream()
                .collect(Collectors.groupingBy(WorkflowNodeBranchPO::getWorkflowNodeCode));

        // 3. 加载所有相关条件组
        List<String> conditionGroupCodes = allBranches.stream()
                .map(WorkflowNodeBranchPO::getConditionGroupCode)
                .filter(code -> code != null && !code.isEmpty())
                .distinct()
                .collect(Collectors.toList());
        Map<String, WorkflowConditionGroupPO> conditionGroupMap = loadConditionGroups(conditionGroupCodes);

        // 4. 构建条件评估上下文
        ConditionEvaluator.ConditionContext conditionContext = buildConditionContext(instancePO, businessSnapshot);

        // 5. 沿图遍历，预解析条件分支逻辑节点，确定唯一的审批路径
        List<EmsWorkflowNodePO> resolvedPath = GraphPathResolver.resolvePath(
                allNodes, allTransitions, nodeBranchMap, conditionGroupMap,
                conditionEvaluator, conditionContext);
        log.info("GraphEngine-路径预解析完成: path={}",
                resolvedPath.stream().map(EmsWorkflowNodePO::getWorkflowNodeCode).collect(Collectors.toList()));

        // 6. 按遍历顺序重排 serialNum
        for (int i = 0; i < resolvedPath.size(); i++) {
            resolvedPath.get(i).setSerialNum(i * 10);
        }

        // 7. 创建实例节点（仅路径上的节点，不含 LOGIC 节点）
        List<EmsWorkflowInstanceNodePO> instanceNodePOList = new ArrayList<>();
        List<EmsWorkflowInstanceNodeHierarchyPO> hierarchyPOList = new ArrayList<>();
        long hierarchyCount = resolvedPath.stream()
                .mapToLong(n -> nodeRecipientMap.getOrDefault(n.getWorkflowNodeCode(), new ArrayList<>()).size())
                .sum();
        List<String> hierarchyCodeList = sequenceGenerator.getBatchIncreaseSeq(
                SequenceEnum.WORKFLOW_INSTANCE_NODE_HIERARCHY, Math.max(1, (int) hierarchyCount));
        Iterator<String> hierarchyCodeIterator = hierarchyCodeList.iterator();
        for (EmsWorkflowNodePO workflowNodePO : resolvedPath) {
            EmsWorkflowInstanceNodePO instanceNodePO = new EmsWorkflowInstanceNodePO();
            instanceNodePO.setWorkflowInstanceCode(workflowInstanceCode);
            instanceNodePO.setWorkflowNodeCode(workflowNodePO.getWorkflowNodeCode());
            instanceNodePO.setNodeStatus(WorkflowStatusEnum.PENDING.getCode());
            instanceNodePO.setNodeType(workflowNodePO.getNodeType());
            instanceNodePO.setSerialNum(workflowNodePO.getSerialNum());
            instanceNodePO.setApprovalMethod(workflowNodePO.getApprovalMethod());
            instanceNodePOList.add(instanceNodePO);

            List<EmsWorkflowNodeRecipientPO> nodeRecipientPOList =
                    nodeRecipientMap.get(workflowNodePO.getWorkflowNodeCode());
            if (ObjectUtil.isEmpty(nodeRecipientPOList)) continue;

            Set<String> nodeApprovalUsers = new HashSet<>();
            for (EmsWorkflowNodeRecipientPO nodeRecipientPO : nodeRecipientPOList) {
                EmsWorkflowInstanceNodeHierarchyPO hierarchyPO = new EmsWorkflowInstanceNodeHierarchyPO();
                if (hierarchyCodeIterator.hasNext()) {
                    hierarchyPO.setHierarchyCode(hierarchyCodeIterator.next());
                }
                setNodeRecipient(instancePO, nodeRecipientPO, hierarchyPO, nodeApprovalUsers);
                hierarchyPO.setWorkflowInstanceCode(workflowInstanceCode);
                hierarchyPO.setWorkflowNodeCode(workflowNodePO.getWorkflowNodeCode());
                hierarchyPOList.add(hierarchyPO);
            }
        }

        // 8. 构建快照（节点列表为预解析后的路径，连线保留用于追溯）
        instancePO.setWorkflowSnapshot(buildGraphSnapshot(
                workflowPO, resolvedPath, nodeRecipientMap, allTransitions));

        workflowInstanceService.save(instancePO);
        workflowInstanceNodeService.saveBatch(instanceNodePOList);
        nodeHierarchyService.saveBatch(hierarchyPOList);
        return workflowInstanceCode;
    }

    /**
     * 加载条件组及其嵌套子条件组
     */
    private Map<String, WorkflowConditionGroupPO> loadConditionGroups(List<String> groupCodes) {
        if (groupCodes == null || groupCodes.isEmpty()) {
            return java.util.Collections.emptyMap();
        }

        Map<String, WorkflowConditionGroupPO> result = new java.util.HashMap<>();
        Set<String> loadedCodes = new HashSet<>();

        // 递归加载所有条件组（包括子条件组）
        java.util.Deque<String> toLoad = new java.util.ArrayDeque<>(groupCodes);
        while (!toLoad.isEmpty()) {
            String code = toLoad.poll();
            if (loadedCodes.contains(code)) {
                continue;
            }
            WorkflowConditionGroupPO group = conditionGroupService.getByGroupCode(code);
            if (group != null) {
                result.put(code, group);
                loadedCodes.add(code);
                // 加载子条件组
                List<WorkflowConditionGroupPO> children = conditionGroupService.getChildGroupsByParentCode(code);
                for (WorkflowConditionGroupPO child : children) {
                    if (!loadedCodes.contains(child.getGroupCode())) {
                        toLoad.add(child.getGroupCode());
                    }
                }
            }
        }
        return result;
    }

    /**
     * 构建条件评估上下文
     */
    private ConditionEvaluator.ConditionContext buildConditionContext(EmsWorkflowInstancePO instancePO, String businessSnapshot) {
        ConditionEvaluator.ConditionContext context = new ConditionEvaluator.ConditionContext();
        context.setBusinessCode(instancePO.getBusinessCode());
        context.setBusinessType(instancePO.getBusinessType());
        context.setWorkflowInstanceCode(instancePO.getWorkflowInstanceCode());
        context.setSubmitterCode(instancePO.getSubmitUserCode());
        context.setBizOrganizationCode(instancePO.getAssociationCode());

        // 解析业务快照
        if (ObjectUtil.isNotEmpty(businessSnapshot)) {
            try {
                context.setBusinessSnapshot(businessSnapshot);
            } catch (Exception e) {
                log.warn("解析业务快照失败: {}", businessSnapshot, e);
            }
        }

        return context;
    }

    /**
     * 构建快照 — 节点列表为预解析路径，连线保留用于追溯
     */
    private String buildGraphSnapshot(EmsWorkflowPO workflowPO,
                                       List<EmsWorkflowNodePO> resolvedNodes,
                                       Map<String, List<EmsWorkflowNodeRecipientPO>> nodeRecipientMap,
                                       List<EmsWorkflowTransitionPO> transitionPOList) {
        WorkflowSnapshotDTO snapshot = new WorkflowSnapshotDTO();
        snapshot.setWorkflow(BeanUtil.copyProperties(workflowPO, WorkflowDTO.class));

        List<WorkflowNodeDTO> nodeDTOS = new ArrayList<>();
        for (EmsWorkflowNodePO nodePO : resolvedNodes) {
            WorkflowNodeDTO nodeDTO = BeanUtil.copyProperties(nodePO, WorkflowNodeDTO.class);
            nodeDTO.setNodeRecipientList(BeanUtil.copyToList(
                    nodeRecipientMap.get(nodeDTO.getWorkflowNodeCode()), WorkflowNodeRecipientDTO.class));
            nodeDTO.setSerialNum(nodePO.getSerialNum());
            nodeDTOS.add(nodeDTO);
        }
        snapshot.setWorkflowNodeList(nodeDTOS);
        snapshot.setTransitionList(BeanUtil.copyToList(transitionPOList, WorkflowTransitionDTO.class));

        return JSONUtil.toJsonStr(snapshot);
    }

    // ==================== 流程启动 ====================

    // ==================== 运行时导航（serialNum 线性推进，与 Token 联动）====================

    @Override
    public WorkflowNodeDTO getInstanceFirstNode(EmsWorkflowInstancePO instancePO) {
        return getSnapshotNodes(instancePO).stream()
                .filter(node -> WorkflowNodeTypeEnum.START.getCode().equals(node.getNodeType()))
                .findFirst().orElse(null);
    }

    @Override
    public WorkflowNodeDTO getInstanceCurrentNode(EmsWorkflowInstancePO instancePO) {
        List<WorkflowNodeDTO> nodes = getSnapshotNodes(instancePO);
        return nodes.stream().filter(node -> node.getSerialNum().equals(instancePO.getCurrentSerialNum())).findFirst().orElse(null);
    }

    @Override
    public WorkflowNodeDTO getInstanceNextNode(EmsWorkflowInstancePO instancePO, String workflowNodeCode) {
        List<WorkflowNodeDTO> nodes = getSnapshotNodes(instancePO);
        return nodes.stream()
                .filter(n -> n.getSerialNum() > instancePO.getCurrentSerialNum())
                .min(java.util.Comparator.comparing(WorkflowNodeDTO::getSerialNum))
                .orElse(null);
    }

    @Override
    public WorkflowNodeDTO getInstanceEndNode(EmsWorkflowInstancePO instancePO) {
        log.info("获取结束节点:workflowInstanceCode={}", instancePO.getWorkflowInstanceCode());
        List<WorkflowNodeDTO> nodes = getSnapshotNodes(instancePO);
        return nodes.stream()
                .filter(node -> WorkflowNodeTypeEnum.END.getCode().equals(node.getNodeType()))
                .findFirst().orElse(null);
    }

    protected EmsWorkflowNodePO evaluateNextNode(EmsWorkflowNodePO workflowNodePO,
                                                 EmsWorkflowInstancePO instancePO) {
        return workflowNodePO;
    }


    private WorkflowNodeDTO findNodeInSnapshot(EmsWorkflowInstancePO instancePO, String nodeCode) {
        return getSnapshotNodes(instancePO).stream()
                .filter(n -> n.getWorkflowNodeCode().equals(nodeCode))
                .findFirst().orElse(null);
    }

    // ==================== Token 管理 ====================
//
//    private void createToken(String workflowInstanceCode, String nodeCode) {
//        EmsWorkflowInstanceTokenPO token = new EmsWorkflowInstanceTokenPO();
//        token.setTokenCode(IdUtil.fastSimpleUUID());
//        token.setWorkflowInstanceCode(workflowInstanceCode);
//        token.setNodeCode(nodeCode);
//        token.setTokenStatus(0);
//        token.setArriveTime(new Date());
//        workflowInstanceTokenService.save(token);
//        log.info("Token 创建: workflowInstanceCode={}, nodeCode={}, tokenCode={}",
//                workflowInstanceCode, nodeCode, token.getTokenCode());
//    }
//
//    private void consumeTokenAtNode(String workflowInstanceCode, String nodeCode) {
//        List<EmsWorkflowInstanceTokenPO> tokens = workflowInstanceTokenService
//                .getByNodeCode(workflowInstanceCode, nodeCode);
//        for (EmsWorkflowInstanceTokenPO token : tokens) {
//            token.setTokenStatus(1);
//            token.setGmtModified(new Date());
//            workflowInstanceTokenService.updateById(token);
//            log.info("Token 消费: tokenCode={}, nodeCode={}", token.getTokenCode(), nodeCode);
//        }
//    }
//
//    private void consumeAllTokens(String workflowInstanceCode) {
//        List<EmsWorkflowInstanceTokenPO> tokens = workflowInstanceTokenService
//                .getByInstanceCode(workflowInstanceCode);
//        for (EmsWorkflowInstanceTokenPO token : tokens) {
//            token.setTokenStatus(1);
//            token.setGmtModified(new Date());
//        }
//        workflowInstanceTokenService.updateBatchById(tokens);
//        log.info("所有 Token 已消费: workflowInstanceCode={}", workflowInstanceCode);
//    }

}
