package com.basil.flow.core;

import cn.hutool.core.util.ObjectUtil;
import com.basil.flow.common.enums.SequenceEnum;
import com.basil.flow.common.enums.WorkflowNodeTypeEnum;
import com.basil.flow.common.enums.WorkflowStatusEnum;
import com.basil.flow.model.WorkflowNodeDTO;
import com.basil.flow.model.po.*;
import com.basil.flow.service.*;
import com.basil.flow.common.redis.SequenceGenerator;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @Author luole
 * description:序列号驱动的流程引擎
 */
@Component
@Slf4j
public class SerialWorkflowEngine extends AbstractWorkflowEngine {
    @Resource
    private WorkflowNodeService workflowNodeService;
    @Resource
    private WorkflowInstanceService workflowInstanceService;
    @Resource
    private WorkflowNodeRecipientService workflowNodeRecipientService;
    @Resource
    private SequenceGenerator sequenceGenerator;
    @Resource
    private WorkflowInstanceNodeHierarchyService nodeHierarchyService;
    @Resource
    private WorkflowInstanceNodeService workflowInstanceNodeService;
    @Resource
    private WorkflowConditionGroupService workflowConditionGroupService;

    @Override
    public String createWorkflowInstance(WorkflowPO workflowPO, String associationCode, String submitter, String businessCode, String businessType, String businessSnapshot) {
        log.info("SerialWorkflowEngine-createWorkflowInstance:workflowPO={},associationCode={},submitter={},businessCode={},businessType={}", workflowPO, associationCode, submitter, businessCode, businessType);
        WorkflowInstancePO instancePO = new WorkflowInstancePO();
        String workflowInstanceCode = sequenceGenerator.getIncreaseSeq(SequenceEnum.WORKFLOW_INSTANCE);
        instancePO.setWorkflowInstanceCode(workflowInstanceCode);
        instancePO.setWorkflowCode(workflowPO.getWorkflowCode());
        instancePO.setBusinessCode(businessCode);
        instancePO.setBusinessType(businessType);
        instancePO.setWorkflowCode(workflowPO.getWorkflowCode());
        instancePO.setSubmitUserCode(submitter);
        instancePO.setBeginTime(new Date());
        instancePO.setStatus(WorkflowStatusEnum.SUBMITTED.getCode());
        instancePO.setCreator(submitter);
        instancePO.setBusinessSnapshot(businessSnapshot);
        List<WorkflowNodePO> workflowNodePOList = workflowNodeService.getByWorkflowCode(workflowPO.getWorkflowCode());
        List<String> nodeCodeList = workflowNodePOList.stream().map(WorkflowNodePO::getWorkflowNodeCode).collect(Collectors.toList());
        List<WorkflowNodeRecipientPO> recipientPOList = workflowNodeRecipientService.getByWorkflowNodeList(nodeCodeList);
        Map<String, List<WorkflowNodeRecipientPO>> nodeRecipientMap = recipientPOList.stream().collect(Collectors.groupingBy(WorkflowNodeRecipientPO::getWorkflowNodeCode));
        List<WorkflowConditionGroupPO> nodeGroupPoList = workflowConditionGroupService.getTopGroupsByNodeCodeList(nodeCodeList);
        Map<String, WorkflowConditionGroupPO> nodeGroupMap = nodeGroupPoList.stream().collect(Collectors.toMap(WorkflowConditionGroupPO::getNodeCode, v -> v, (v1, v2) -> v1));
        List<WorkflowInstanceNodeHierarchyPO> instanceNodeHierarchyPOList = new ArrayList<>();
        List<WorkflowInstanceNodePO> instanceNodePOList = new ArrayList<>();
        List<String> hierarchyCodeList = sequenceGenerator.getBatchIncreaseSeq(SequenceEnum.WORKFLOW_INSTANCE_NODE_HIERARCHY, recipientPOList.size());
        Iterator<String> hierarchyCodeIterator = hierarchyCodeList.iterator();
        //实际运行时的节点路径
        List<WorkflowNodePO> runtimeWorkflowNodePOList = new java.util.ArrayList<>();
        //节点严格按序列号排序
        workflowNodePOList.sort(Comparator.comparingInt(WorkflowNodePO::getSerialNum));
        //执行节点条件判断确定最终审批路径
        workflowNodePOList.forEach(workflowNodePO -> {
            if (!nodeGroupMap.containsKey(workflowNodePO.getWorkflowNodeCode())) {
                runtimeWorkflowNodePOList.add(workflowNodePO);
            } else if(evaluateNodeCondition(workflowNodePO, nodeGroupMap.get(workflowNodePO.getWorkflowNodeCode()), instancePO)){
                runtimeWorkflowNodePOList.add(workflowNodePO);
            }
        });
        for (WorkflowNodePO workflowNodePO : runtimeWorkflowNodePOList) {
            log.info("生成审批实例节点：{}", workflowNodePO.getWorkflowNodeCode());
            WorkflowInstanceNodePO instanceNodePO = new WorkflowInstanceNodePO();
            instanceNodePO.setWorkflowInstanceCode(workflowInstanceCode);
            instanceNodePO.setWorkflowNodeCode(workflowNodePO.getWorkflowNodeCode());
            instanceNodePO.setNodeStatus(WorkflowStatusEnum.PENDING.getCode());
            instanceNodePO.setSerialNum(workflowNodePO.getSerialNum());
            instanceNodePO.setNodeType(workflowNodePO.getNodeType());
            instanceNodePO.setApprovalMethod(workflowNodePO.getApprovalMethod());
            instanceNodePOList.add(instanceNodePO);
            List<WorkflowNodeRecipientPO> nodeRecipientPOList = nodeRecipientMap.get(workflowNodePO.getWorkflowNodeCode());
            if (ObjectUtil.isEmpty(nodeRecipientPOList)) {
                log.info("未找到审批节点接收者:workflowInstanceCode={},workflowNodeDTO={}", workflowInstanceCode, workflowNodePO);
                continue;
            }
            Set<String> nodeApprovalUsers = new HashSet<>();
            for (WorkflowNodeRecipientPO nodeRecipientPO : nodeRecipientPOList) {
                log.info("生成审批实例节点审批层次，{}", workflowNodePO.getWorkflowNodeCode());
                WorkflowInstanceNodeHierarchyPO instanceNodeHierarchyPO = new WorkflowInstanceNodeHierarchyPO();
                if (hierarchyCodeIterator.hasNext()) {
                    instanceNodeHierarchyPO.setHierarchyCode(hierarchyCodeIterator.next());
                }
                setNodeRecipient(instancePO, nodeRecipientPO, instanceNodeHierarchyPO, nodeApprovalUsers);
                instanceNodeHierarchyPO.setWorkflowInstanceCode(workflowInstanceCode);
                instanceNodeHierarchyPO.setWorkflowNodeCode(workflowNodePO.getWorkflowNodeCode());
                instanceNodeHierarchyPOList.add(instanceNodeHierarchyPO);
            }
        }
        instancePO.setWorkflowSnapshot(buildWorkflowSnapshot(workflowPO, runtimeWorkflowNodePOList, nodeRecipientMap));
        workflowInstanceService.save(instancePO);
        workflowInstanceNodeService.saveBatch(instanceNodePOList);
        nodeHierarchyService.saveBatch(instanceNodeHierarchyPOList);
        return workflowInstanceCode;
    }


    @Override
    public WorkflowNodeDTO getInstanceNextNode(WorkflowInstancePO instancePO, String workflowNodeCode) {
        log.info("获取下一节点:workflowInstanceCode={},workflowNodeCode={}", instancePO.getWorkflowInstanceCode(), workflowNodeCode);
        List<WorkflowNodeDTO> workflowNodeDTOS = getSnapshotNodes(instancePO);
        //取节点列表中节点中当前节点之后的最小节点
        return workflowNodeDTOS.stream().filter(node -> node.getSerialNum() > instancePO.getCurrentSerialNum()).min(Comparator.comparing(WorkflowNodeDTO::getSerialNum)).orElse(null);
    }
    @Override
    public WorkflowNodeDTO getInstanceEndNode(WorkflowInstancePO instancePO) {
        log.info("获取结束节点:workflowInstanceCode={}", instancePO.getWorkflowInstanceCode());
        List<WorkflowNodeDTO> workflowNodeDTOS = getSnapshotNodes(instancePO);
        //取节点列表中节点中的结束类型节点
        return workflowNodeDTOS.stream().filter(node -> node.getNodeType().equals(WorkflowNodeTypeEnum.END.getCode())).findFirst().orElse(null);
    }

    @Override
    public WorkflowNodeDTO getInstanceCurrentNode(WorkflowInstancePO instancePO) {
        log.info("获取当前审批节点:workflowInstanceCode={}", instancePO.getWorkflowInstanceCode());
        List<WorkflowNodeDTO> workflowNodeDTOS = getSnapshotNodes(instancePO);
        return workflowNodeDTOS.stream().filter(node -> node.getSerialNum().equals(instancePO.getCurrentSerialNum())).findFirst().orElse(null);
    }

    @Override
    public WorkflowNodeDTO getInstanceFirstNode(WorkflowInstancePO instancePO) {
        log.info("获取当前审批节点:workflowInstanceCode={}", instancePO.getWorkflowInstanceCode());
        List<WorkflowNodeDTO> workflowNodeDTOS = getSnapshotNodes(instancePO);
        return workflowNodeDTOS.stream().filter(node -> node.getNodeType().equals(WorkflowNodeTypeEnum.START.getCode())).findFirst().orElse(null);
    }


}

