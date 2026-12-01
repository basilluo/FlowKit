package com.basil.flow.core;

import cn.hutool.core.util.ObjectUtil;
import com.basil.flow.common.enums.SequenceEnum;
import com.basil.flow.common.enums.WorkflowNodeTypeEnum;
import com.basil.flow.common.enums.WorkflowStatusEnum;
import com.basil.flow.model.WorkflowNodeDTO;
import com.basil.flow.model.po.*;
import com.basil.flow.service.workflow.*;
import com.basil.flow.model.po.*;
import com.basil.flow.service.WorkflowConditionGroupService;
import com.basil.flow.service.workflow.*;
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
    private EmsWorkflowNodeService workflowNodeService;
    @Resource
    private EmsWorkflowInstanceService workflowInstanceService;
    @Resource
    private EmsWorkflowNodeRecipientService workflowNodeRecipientService;
    @Resource
    private SequenceGenerator sequenceGenerator;
    @Resource
    private EmsWorkflowInstanceNodeHierarchyService nodeHierarchyService;
    @Resource
    private EmsWorkflowInstanceNodeService workflowInstanceNodeService;
    @Resource
    private WorkflowConditionGroupService workflowConditionGroupService;

    @Override
    public String createWorkflowInstance(EmsWorkflowPO workflowPO, String associationCode, String submitter, String businessCode, String businessType, String businessSnapshot) {
        log.info("SerialWorkflowEngine-createWorkflowInstance:workflowPO={},associationCode={},submitter={},businessCode={},businessType={}", workflowPO, associationCode, submitter, businessCode, businessType);
        EmsWorkflowInstancePO instancePO = new EmsWorkflowInstancePO();
        String workflowInstanceCode = sequenceGenerator.getIncreaseSeq(SequenceEnum.WORKFLOW_INSTANCE);
        instancePO.setWorkflowInstanceCode(workflowInstanceCode);
        instancePO.setWorkflowCode(workflowPO.getWorkflowCode());
        instancePO.setAssociationCode(associationCode);
        instancePO.setBusinessCode(businessCode);
        instancePO.setBusinessType(businessType);
        instancePO.setWorkflowCode(workflowPO.getWorkflowCode());
        instancePO.setSubmitUserCode(submitter);
        instancePO.setBeginTime(new Date());
        instancePO.setStatus(WorkflowStatusEnum.SUBMITTED.getCode());
        instancePO.setCreator(submitter);
        instancePO.setBusinessSnapshot(businessSnapshot);
        List<EmsWorkflowNodePO> workflowNodePOList = workflowNodeService.getByWorkflowCode(workflowPO.getWorkflowCode());
        List<String> nodeCodeList = workflowNodePOList.stream().map(EmsWorkflowNodePO::getWorkflowNodeCode).collect(Collectors.toList());
        List<EmsWorkflowNodeRecipientPO> recipientPOList = workflowNodeRecipientService.getByWorkflowNodeList(nodeCodeList);
        Map<String, List<EmsWorkflowNodeRecipientPO>> nodeRecipientMap = recipientPOList.stream().collect(Collectors.groupingBy(EmsWorkflowNodeRecipientPO::getWorkflowNodeCode));
        List<WorkflowConditionGroupPO> nodeGroupPoList = workflowConditionGroupService.getTopGroupsByNodeCodeList(nodeCodeList);
        Map<String, WorkflowConditionGroupPO> nodeGroupMap = nodeGroupPoList.stream().collect(Collectors.toMap(WorkflowConditionGroupPO::getNodeCode, v -> v, (v1, v2) -> v1));
        List<EmsWorkflowInstanceNodeHierarchyPO> instanceNodeHierarchyPOList = new ArrayList<>();
        List<EmsWorkflowInstanceNodePO> instanceNodePOList = new ArrayList<>();
        List<String> hierarchyCodeList = sequenceGenerator.getBatchIncreaseSeq(SequenceEnum.WORKFLOW_INSTANCE_NODE_HIERARCHY, recipientPOList.size());
        Iterator<String> hierarchyCodeIterator = hierarchyCodeList.iterator();
        //实际运行时的节点路径
        List<EmsWorkflowNodePO> runtimeWorkflowNodePOList = new java.util.ArrayList<>();
        //节点严格按序列号排序
        workflowNodePOList.sort(Comparator.comparingInt(EmsWorkflowNodePO::getSerialNum));
        //执行节点条件判断确定最终审批路径
        workflowNodePOList.forEach(workflowNodePO -> {
            if (!nodeGroupMap.containsKey(workflowNodePO.getWorkflowNodeCode())) {
                runtimeWorkflowNodePOList.add(workflowNodePO);
            } else if(evaluateNodeCondition(workflowNodePO, nodeGroupMap.get(workflowNodePO.getWorkflowNodeCode()), instancePO)){
                runtimeWorkflowNodePOList.add(workflowNodePO);
            }
        });
        for (EmsWorkflowNodePO workflowNodePO : runtimeWorkflowNodePOList) {
            log.info("生成审批实例节点：{}", workflowNodePO.getWorkflowNodeCode());
            EmsWorkflowInstanceNodePO instanceNodePO = new EmsWorkflowInstanceNodePO();
            instanceNodePO.setWorkflowInstanceCode(workflowInstanceCode);
            instanceNodePO.setWorkflowNodeCode(workflowNodePO.getWorkflowNodeCode());
            instanceNodePO.setNodeStatus(WorkflowStatusEnum.PENDING.getCode());
            instanceNodePO.setSerialNum(workflowNodePO.getSerialNum());
            instanceNodePO.setNodeType(workflowNodePO.getNodeType());
            instanceNodePO.setApprovalMethod(workflowNodePO.getApprovalMethod());
            instanceNodePOList.add(instanceNodePO);
            List<EmsWorkflowNodeRecipientPO> nodeRecipientPOList = nodeRecipientMap.get(workflowNodePO.getWorkflowNodeCode());
            if (ObjectUtil.isEmpty(nodeRecipientPOList)) {
                log.info("未找到审批节点接收者:workflowInstanceCode={},workflowNodeDTO={}", workflowInstanceCode, workflowNodePO);
                continue;
            }
            Set<String> nodeApprovalUsers = new HashSet<>();
            for (EmsWorkflowNodeRecipientPO nodeRecipientPO : nodeRecipientPOList) {
                log.info("生成审批实例节点审批层次，{}", workflowNodePO.getWorkflowNodeCode());
                EmsWorkflowInstanceNodeHierarchyPO instanceNodeHierarchyPO = new EmsWorkflowInstanceNodeHierarchyPO();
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
    public WorkflowNodeDTO getInstanceNextNode(EmsWorkflowInstancePO instancePO, String workflowNodeCode) {
        log.info("获取下一节点:workflowInstanceCode={},workflowNodeCode={}", instancePO.getWorkflowInstanceCode(), workflowNodeCode);
        List<WorkflowNodeDTO> workflowNodeDTOS = getSnapshotNodes(instancePO);
        //取节点列表中节点中当前节点之后的最小节点
        return workflowNodeDTOS.stream().filter(node -> node.getSerialNum() > instancePO.getCurrentSerialNum()).min(Comparator.comparing(WorkflowNodeDTO::getSerialNum)).orElse(null);
    }
    @Override
    public WorkflowNodeDTO getInstanceEndNode(EmsWorkflowInstancePO instancePO) {
        log.info("获取结束节点:workflowInstanceCode={}", instancePO.getWorkflowInstanceCode());
        List<WorkflowNodeDTO> workflowNodeDTOS = getSnapshotNodes(instancePO);
        //取节点列表中节点中的结束类型节点
        return workflowNodeDTOS.stream().filter(node -> node.getNodeType().equals(WorkflowNodeTypeEnum.END.getCode())).findFirst().orElse(null);
    }

    @Override
    public WorkflowNodeDTO getInstanceCurrentNode(EmsWorkflowInstancePO instancePO) {
        log.info("获取当前审批节点:workflowInstanceCode={}", instancePO.getWorkflowInstanceCode());
        List<WorkflowNodeDTO> workflowNodeDTOS = getSnapshotNodes(instancePO);
        return workflowNodeDTOS.stream().filter(node -> node.getSerialNum().equals(instancePO.getCurrentSerialNum())).findFirst().orElse(null);
    }

    @Override
    public WorkflowNodeDTO getInstanceFirstNode(EmsWorkflowInstancePO instancePO) {
        log.info("获取当前审批节点:workflowInstanceCode={}", instancePO.getWorkflowInstanceCode());
        List<WorkflowNodeDTO> workflowNodeDTOS = getSnapshotNodes(instancePO);
        return workflowNodeDTOS.stream().filter(node -> node.getNodeType().equals(WorkflowNodeTypeEnum.START.getCode())).findFirst().orElse(null);
    }


}

