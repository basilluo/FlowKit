package com.basil.flow.core;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.ObjectUtil;
import com.alibaba.fastjson.JSONObject;
import com.basil.flow.api.dto.BusinessParam;
import com.basil.flow.common.base.exception.AppException;
import com.basil.flow.common.base.exception.BusinessAssert;
import com.basil.flow.common.enums.FlowErrorEnum;
import com.basil.flow.common.enums.WorkflowApprovalMethodEnum;
import com.basil.flow.common.enums.WorkflowSendOaEventTypeEnum;
import com.basil.flow.common.enums.WorkflowStatusEnum;
import com.basil.flow.common.util.AfterCommitExecutor;
import com.basil.flow.model.po.*;
import com.basil.flow.service.workflow.EmsPushTaskService;
import com.basil.flow.service.workflow.EmsWorkflowInstanceNodeRecipientService;
import com.basil.flow.service.workflow.EmsWorkflowInstanceNodeService;
import com.basil.flow.service.workflow.EmsWorkflowInstanceService;
import com.basil.flow.common.enums.*;
import com.basil.flow.api.param.ApprovalRule;
import com.basil.flow.core.approvalRule.ApprovalRuleRegistry;
import com.basil.flow.core.node.AbstractWorkflowNodeStrategy;
import com.basil.flow.core.node.WorkflowNode;
import com.basil.flow.core.util.ConditionEvaluator;
import com.basil.flow.model.WorkflowDTO;
import com.basil.flow.model.WorkflowNodeDTO;
import com.basil.flow.model.WorkflowNodeRecipientDTO;
import com.basil.flow.model.WorkflowSnapshotDTO;
import com.basil.flow.model.po.*;
import com.basil.flow.mq.producer.FlowEngineMqProducer;
import com.basil.flow.service.workflow.*;
import lombok.extern.slf4j.Slf4j;


import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @Author luole
 * description:
 */
@Slf4j
public abstract class AbstractWorkflowEngine implements WorkflowEngine {
    @Resource
    private EmsPushTaskService pushTaskService;
    @Resource
    private EmsWorkflowInstanceNodeRecipientService nodeRecipientService;
    @Resource
    private EmsWorkflowInstanceService workflowInstanceService;
    @Resource
    private FlowEngineMqProducer flowEngineMqProducer;
    @Resource
    private AfterCommitExecutor afterCommitExecutor;
    @Resource
    private EmsWorkflowInstanceNodeService workflowInstanceNodeService;
    @Resource
    private ConditionEvaluator conditionEvaluator;


    @Override
    public void startWorkflow(String workflowInstanceCode) {
        log.info("开始审批流程:workflowInstanceCode={}", workflowInstanceCode);
        EmsWorkflowInstancePO instancePO = workflowInstanceService.getByInstanceCode(workflowInstanceCode);
        WorkflowNodeDTO firstNode = getInstanceFirstNode(instancePO);
        if (firstNode == null) {
            log.info("审批流程:workflowInstanceCode={},无开始节点", workflowInstanceCode);
            return;
        }
        instancePO.setStatus(WorkflowStatusEnum.APPROVING.getCode());
        instancePO.setCurrentSerialNum(firstNode.getSerialNum());
        instancePO.setGmtModified(new Date());
        workflowInstanceService.updateById(instancePO);
        //判断节点类型
        WorkflowNode strategy = AbstractWorkflowNodeStrategy.getStrategy(firstNode.getNodeType());
        if (strategy != null) {
            //将节点执行推迟到事务提交后，避免与 jumpNextNode 的 REQUIRES_NEW 竞争 instance 行锁
            afterCommitExecutor.execute(() -> {
                try {
                    strategy.execute(instancePO, firstNode);
                } catch (Exception e) {
                    log.error("首节点执行失败，事务已提交需人工补偿处理:workflowInstanceCode={}", workflowInstanceCode, e);
                }
            });

        } else {
            log.info("未找到审批节点处理方法:workflowInstanceCode={},workflowNodeDTO={}", workflowInstanceCode, firstNode);
            throw new AppException(FlowErrorEnum.NODE_STRATEGY_NOT_FOUND);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void approveWorkflow(String workflowInstanceCode, String recipientCode, String approvalUserCode, String approvalUserName, String remark) {
        log.info("同意审批流程:workflowInstanceCode={},recipientCode={},approvalUserCode={},approvalUserName={},remark={}", workflowInstanceCode, recipientCode, approvalUserCode, approvalUserName, remark);
        EmsWorkflowInstancePO instancePO = workflowInstanceService.getByInstanceCode(workflowInstanceCode);
        //更新当前审批事项
        nodeRecipientService.updateRecipientDealt(instancePO.getWorkflowInstanceCode(), recipientCode, approvalUserCode, approvalUserName, WorkflowStatusEnum.APPROVED, remark);
        //获取当前节点信息
        WorkflowNodeDTO node = getInstanceCurrentNode(instancePO);
        WorkflowNodeDTO finalNextNode;
        //节点是否能通过
        if (nodeCouldPass(instancePO.getWorkflowInstanceCode(), node)) {
            log.info("审批流程:workflowInstanceCode={},nodeCode={},通过", workflowInstanceCode, instancePO.getCurrentSerialNum());
            //更新节点其他未审批的审批事项状态都为已失效
            nodeRecipientService.updateNotDealtToExpired(instancePO.getWorkflowInstanceCode(), node.getWorkflowNodeCode(), WorkflowStatusEnum.INVALID, null);
            //更新实例节点状态为已审批
            workflowInstanceNodeService.updateStatus(instancePO.getWorkflowInstanceCode(), node.getWorkflowNodeCode(), WorkflowStatusEnum.APPROVED, null, DateUtil.date());
            //获取下一个节点信息
            WorkflowNodeDTO nextNode = getInstanceNextNode(instancePO, node.getWorkflowNodeCode());
            //更新当前节点信息
            log.info("更新当前节点信息:workflowInstanceCode={},nodeCode={}", workflowInstanceCode, nextNode.getWorkflowNodeCode());
            instancePO.setCurrentSerialNum(nextNode.getSerialNum());
            instancePO.setGmtModified(new Date());
            workflowInstanceService.updateById(instancePO);
            finalNextNode = nextNode;
        } else {
            finalNextNode = null;
        }
        afterCommitExecutor.execute(() -> {
            log.info("审批流程:workflowInstanceCode={},nodeCode={},审批已办推送oa事件", workflowInstanceCode, instancePO.getCurrentSerialNum());
            flowEngineMqProducer.sendOaEvent(instancePO.getWorkflowCode(), instancePO.getWorkflowInstanceCode(), node.getWorkflowNodeCode(), WorkflowSendOaEventTypeEnum.APPROVAL_DONE, approvalUserCode);
            //如果节点是或签，给该节点的其他审批人(刚被置为已失效)推一条已办消息
            if (WorkflowApprovalMethodEnum.ANY_ONE.getCode().equals(node.getApprovalMethod())) {
                log.info("开始执行节点其他已失效审批人已办推送oa事件:workflowInstanceCode={},nodeCode={}", workflowInstanceCode, node.getWorkflowNodeCode());
                List<EmsWorkflowInstanceNodeRecipientPO> nodeExpiredRecipientPOS = nodeRecipientService.getNodeExpiredRecipientList(instancePO.getWorkflowInstanceCode(), node.getWorkflowNodeCode());
                List<String> expiredApprovalUserCodes = nodeExpiredRecipientPOS.stream().map(EmsWorkflowInstanceNodeRecipientPO::getApprovalUserCode).collect(Collectors.toList());
                String receiverCode = String.join(",", expiredApprovalUserCodes);
                flowEngineMqProducer.sendOaEvent(instancePO.getWorkflowCode(), instancePO.getWorkflowInstanceCode(), node.getWorkflowNodeCode(), WorkflowSendOaEventTypeEnum.APPROVAL_DONE, receiverCode);

            }
            if (finalNextNode != null) {

                log.info("开始执行下一节点审批流程:workflowInstanceCode={},nodeCode={}", workflowInstanceCode, finalNextNode.getWorkflowNodeCode());
                //判断节点类型
                WorkflowNode strategy = AbstractWorkflowNodeStrategy.getStrategy(finalNextNode.getNodeType());
                //节点前置处理（自动通过或者生成审批事项）
                strategy.execute(instancePO, finalNextNode);
            }

        });
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void rejectWorkflow(String workflowInstanceCode, String recipientCode, String approvalUserCode, String approvalUserName, String remark) {
        log.info("拒绝审批流程:workflowInstanceCode={},recipientCode={},approvalUserCode={},approvalUserName={},remark={}", workflowInstanceCode, recipientCode, approvalUserCode, approvalUserName, remark);
        EmsWorkflowInstancePO instancePO = workflowInstanceService.getByInstanceCode(workflowInstanceCode);
        //更新当前审批事项
        nodeRecipientService.updateRecipientDealt(instancePO.getWorkflowInstanceCode(), recipientCode, approvalUserCode, approvalUserName, WorkflowStatusEnum.REJECTED, remark);
        //获取当前节点信息
        WorkflowNodeDTO node = getInstanceCurrentNode(instancePO);
        if (nodeCouldEnd(instancePO.getWorkflowInstanceCode(), node)) {
            log.info("审节点结束:workflowInstanceCode={}", instancePO.getWorkflowInstanceCode());
            //更新节点其他未审批的审批事项状态都为已失效
            nodeRecipientService.updateNotDealtToExpired(instancePO.getWorkflowInstanceCode(), node.getWorkflowNodeCode(), WorkflowStatusEnum.INVALID, "");
            //更新当前实例节点状态为已拒绝
            workflowInstanceNodeService.updateStatus(instancePO.getWorkflowInstanceCode(), node.getWorkflowNodeCode(), WorkflowStatusEnum.REJECTED, null, DateUtil.date());
            //更新剩余节点状态为已失效
            updateNotDealtNodeToExpired(instancePO, node.getWorkflowNodeCode(), WorkflowStatusEnum.INVALID, "");
            log.info("结束审批流程:workflowInstanceCode={}", instancePO.getWorkflowInstanceCode());
            //获取结束节点执行
            WorkflowNodeDTO endNode = getInstanceEndNode(instancePO);
            //判断节点类型
            WorkflowNode strategy = AbstractWorkflowNodeStrategy.getStrategy(endNode.getNodeType());
            //节点前置处理（自动通过或者生成审批事项）
            strategy.execute(instancePO, endNode);
        }
        afterCommitExecutor.execute(() -> {
            log.info("审批流程:workflowInstanceCode={},nodeCode={},审批推送已办oa事件", workflowInstanceCode, instancePO.getCurrentSerialNum());
            flowEngineMqProducer.sendOaEvent(instancePO.getWorkflowCode(), instancePO.getWorkflowInstanceCode(), node.getWorkflowNodeCode(), WorkflowSendOaEventTypeEnum.APPROVAL_DONE, approvalUserCode);
        });
    }



    @Override
    public void transferWorkflow(String workflowInstanceCode, String recipientCode, String fromUserCode, String fromUserName, String toUserCode, String toUserName, String remark) {
        return;
    }

    @Override
    public void addSignWorkflow(String workflowInstanceCode, String recipientCode, String operatorUserCode, String operatorUserName, String addedUserCode, String addedUserName, String addedOrder, String remark) {
        return;
    }

    @Override
    public void cancelWorkflow(String workflowInstanceCode, String operatorUserCode, String remark) {
        return;
    }
    @Override
    public void retreatWorkflow(String workflowInstanceCode, String currentNodeCode, String targetNodeCode) {
        return;
    }
    /***********************辅助方法******************************/

    private void updateNotDealtNodeToExpired(EmsWorkflowInstancePO instancePO, String workflowNodeCode, WorkflowStatusEnum invalid, String msg) {
        log.info("更新剩余节点状态为已失效:workflowInstanceCode={},workflowNodeCode={},status={},msg={}", instancePO.getWorkflowInstanceCode(), workflowNodeCode, invalid, msg);
        WorkflowSnapshotDTO workflowSnapshotDTO = JSONObject.parseObject(instancePO.getWorkflowSnapshot(), WorkflowSnapshotDTO.class);
        List<WorkflowNodeDTO> workflowNodeDTOS = workflowSnapshotDTO.getWorkflowNodeList();
        //找到比当前处理节点需要大的节点
        List<WorkflowNodeDTO> dealWorkflowNodeDTOList = workflowNodeDTOS.stream().filter(node -> node.getSerialNum() > instancePO.getCurrentSerialNum()).sorted(Comparator.comparing(WorkflowNodeDTO::getSerialNum)).collect(Collectors.toList());
        List<String> nodeCodeList = dealWorkflowNodeDTOList.stream().map(WorkflowNodeDTO::getWorkflowNodeCode).collect(Collectors.toList());
        //更新节点状态为已失效
        workflowInstanceNodeService.updateNotDealtNodeToExpired(instancePO.getWorkflowInstanceCode(), nodeCodeList, invalid);
    }

    private boolean nodeCouldEnd(String workflowInstanceCode, WorkflowNodeDTO node) {
        log.info("判断节点是否能结束:workflowInstanceCode={},workflowNodeDTO={}", workflowInstanceCode, node);
        //可设置节点拒绝策略，现阶段默认结束
        return Boolean.TRUE;
    }

    protected String buildWorkflowSnapshot(EmsWorkflowPO workflowPO, List<EmsWorkflowNodePO> workflowNodePOList, Map<String, List<EmsWorkflowNodeRecipientPO>> nodeRecipientMap) {
        log.info("构建工作流快照：{}", workflowPO);
        WorkflowSnapshotDTO workflowSnapshotDTO = new WorkflowSnapshotDTO();
        WorkflowDTO workflowDTO = BeanUtil.copyProperties(workflowPO, WorkflowDTO.class);
        workflowSnapshotDTO.setWorkflow(workflowDTO);
        List<WorkflowNodeDTO> workflowNodeDTOS = new ArrayList<>();
        for (EmsWorkflowNodePO workflowNodePO : workflowNodePOList) {
            WorkflowNodeDTO workflowNodeDTO = BeanUtil.copyProperties(workflowNodePO, WorkflowNodeDTO.class);
            workflowNodeDTO.setNodeRecipientList(BeanUtil.copyToList(nodeRecipientMap.get(workflowNodeDTO.getWorkflowNodeCode()), WorkflowNodeRecipientDTO.class));
            workflowNodeDTOS.add(workflowNodeDTO);
        }
        workflowSnapshotDTO.setWorkflowNodeList(workflowNodeDTOS);
        return JSONObject.toJSONString(workflowSnapshotDTO);
    }

    protected void setNodeRecipient(EmsWorkflowInstancePO instancePO, EmsWorkflowNodeRecipientPO nodeRecipientPO, EmsWorkflowInstanceNodeHierarchyPO instanceNodeHierarchyPO, Set<String> nodeApprovalUsers) {
        log.info("设置节点接收者：{}", nodeRecipientPO);
        //ApprovalRuleTypeEnum approvalRuleTypeEnum = ApprovalRuleTypeEnum.getByCode(nodeRecipientPO.getApprovalRuleType());
        //BusinessAssert.isTrue(approvalRuleTypeEnum != null, FlowErrorEnum.APPROVAL_RULE_NOT_EXIST, "审批规则不存在");
        String ruleCode = nodeRecipientPO.getApprovalRuleType();
        ApprovalRule approvalRule = ApprovalRuleRegistry.getRule(ruleCode);
        BusinessAssert.isTrue(approvalRule != null, FlowErrorEnum.APPROVAL_RULE_NOT_EXIST, "审批规则不存在");
        //如果节点接收者审批条件存在，则校验审批条件
        if (ObjectUtil.isNotEmpty(nodeRecipientPO.getRuleCode())) {
            if (!checkRuleDetail(nodeRecipientPO.getRuleCode(), nodeRecipientPO.getWorkflowNodeCode())) {
                //不满足条件跳过该接收者
                return;
            }
        }
        BusinessParam businessParam = new BusinessParam();
        businessParam.setSubmitUserCode(instancePO.getSubmitUserCode());
        businessParam.setOrganizationCode(instancePO.getAssociationCode());
        businessParam.setBusinessCode(instancePO.getBusinessCode());
        businessParam.setBusinessType(instancePO.getBusinessType());
        String[] paramValues;
        if (ObjectUtil.isEmpty(nodeRecipientPO.getParamValue())) {
            paramValues = new String[]{};
        } else {
            paramValues = nodeRecipientPO.getParamValue().split(",");
        }
        List<String> approvalUserCodes = approvalRule.getUserCode(businessParam, paramValues);
        //去重
        approvalUserCodes = approvalUserCodes.stream().distinct().collect(Collectors.toList());
        //同节点下单个人只需要产生一条审批事项，所以节点下人员不能重复
        approvalUserCodes = approvalUserCodes.stream().filter(approvalUserCode -> {
            if (!nodeApprovalUsers.contains(approvalUserCode)) {
                nodeApprovalUsers.add(approvalUserCode);
                return true;
            }
            return false;
        }).collect(Collectors.toList());
        instanceNodeHierarchyPO.setApprovalUserCode(String.join(",", approvalUserCodes));
    }

    private boolean checkRuleDetail(String ruleCode, String workflowNodeCode) {
        return true;
    }

    private boolean nodeCouldPass(String workflowInstanceCode, WorkflowNodeDTO node) {
        log.info("判断节点是否能通过:workflowInstanceCode={},nodeCode={}", workflowInstanceCode, node.getWorkflowNodeCode());
        //获取节点审批事项列表
        List<EmsWorkflowInstanceNodeRecipientPO> nodeRecipientPOList = nodeRecipientService.getByInstanceAndNodeCode(workflowInstanceCode, node.getWorkflowNodeCode());
        switch (WorkflowApprovalMethodEnum.getByCode(node.getApprovalMethod())) {
            case ANY_ONE:
                return nodeRecipientPOList.stream().anyMatch(nodeRecipientPO -> nodeRecipientPO.getStatus().equals(WorkflowStatusEnum.APPROVED.getCode()));
            case ALL:
                return nodeRecipientPOList.stream()
                        .filter(r -> !WorkflowStatusEnum.INVALID.getCode().equals(r.getStatus()))
                        .allMatch(nodeRecipientPO -> nodeRecipientPO.getStatus().equals(WorkflowStatusEnum.APPROVED.getCode()));
            default:
                return true;
        }
    }

    /**
     * 节点条件组规则计算，符合规则的才返回该节点信息，不符合规则的，返回null
     *
     * @param workflowNodePO 当前节点
     * @param groupPO        条件组
     * @param instancePO     流程实例（用于构建评估上下文）
     * @return 满足条件返回节点，不满足返回null
     */
    protected Boolean evaluateNodeCondition(EmsWorkflowNodePO workflowNodePO,
                                            WorkflowConditionGroupPO groupPO,
                                            EmsWorkflowInstancePO instancePO) {
        if (workflowNodePO == null) {
            return Boolean.FALSE;
        }

        // 无条件组时默认通过
        if (groupPO == null) {
            log.debug("节点无条件组，默认通过: nodeCode={}", workflowNodePO.getWorkflowNodeCode());
            return Boolean.TRUE;
        }

        // 条件组已禁用，默认通过
        if (!Boolean.TRUE.equals(groupPO.getEnabled())) {
            log.debug("条件组已禁用，默认通过: groupCode={}", groupPO.getId());
            return Boolean.TRUE;
        }

        try {
            // 构建条件评估上下文
            ConditionEvaluator.ConditionContext context = buildConditionContext(instancePO);

            // 评估条件组
            boolean result = conditionEvaluator.evaluateGroup(groupPO, context);

            if (result) {
                log.debug("节点条件评估通过: nodeCode={}, groupCode={}",
                        workflowNodePO.getWorkflowNodeCode(), groupPO.getId());
                return Boolean.TRUE;
            } else {
                log.debug("节点条件评估未通过: nodeCode={}, groupCode={}",
                        workflowNodePO.getWorkflowNodeCode(), groupPO.getId());
                return Boolean.FALSE;
            }
        } catch (Exception e) {
            log.error("节点条件评估异常: nodeCode={}, groupCode={}",
                    workflowNodePO.getWorkflowNodeCode(), groupPO.getId(), e);
            return Boolean.FALSE;
        }
    }

    /**
     * 评估下一节点（考虑条件组）
     *
     * @param workflowNodePO 当前节点
     * @param instancePO     流程实例
     * @return 满足条件的下一节点
     */
    protected EmsWorkflowNodePO evaluateNextNode(EmsWorkflowNodePO workflowNodePO,
                                                 EmsWorkflowInstancePO instancePO) {
        return workflowNodePO;
    }

    /**
     * 构建条件评估上下文
     *
     * @param instancePO 流程实例
     * @return 条件评估上下文
     */
    protected ConditionEvaluator.ConditionContext buildConditionContext(EmsWorkflowInstancePO instancePO) {
        ConditionEvaluator.ConditionContext context = new ConditionEvaluator.ConditionContext();
        if (instancePO == null) {
            return context;
        }

        context.setBusinessCode(instancePO.getBusinessCode());
        context.setBusinessType(instancePO.getBusinessType());
        context.setWorkflowInstanceCode(instancePO.getWorkflowInstanceCode());
        context.setSubmitterCode(instancePO.getSubmitUserCode());
        context.setBizOrganizationCode(instancePO.getAssociationCode());
        // 解析业务快照
        if (ObjectUtil.isNotEmpty(instancePO.getBusinessSnapshot())) {
            try {
                context.setBusinessSnapshot(instancePO.getBusinessSnapshot());
            } catch (Exception e) {
                log.warn("解析业务快照失败: {}", instancePO.getBusinessSnapshot(), e);
            }
        }

        return context;
    }
    // ==================== 快照读取工具 ====================

    protected WorkflowSnapshotDTO getSnapshot(EmsWorkflowInstancePO instancePO) {
        return JSONObject.parseObject(instancePO.getWorkflowSnapshot(), WorkflowSnapshotDTO.class);
    }

    protected List<WorkflowNodeDTO> getSnapshotNodes(EmsWorkflowInstancePO instancePO) {
        return getSnapshot(instancePO).getWorkflowNodeList();
    }
}
