package com.basil.flow.core.node;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.extra.spring.SpringUtil;
import cn.hutool.json.JSONUtil;
import com.basil.flow.common.base.exception.AppException;
import com.basil.flow.api.account.AccountDTO;
import com.basil.flow.api.account.AccountQueryService;
import com.basil.flow.common.constants.CommonConstant;
import com.basil.flow.common.enums.*;
import com.basil.flow.service.workflow.EmsWorkflowInstanceNodeRecipientService;
import com.basil.flow.service.workflow.EmsWorkflowInstanceNodeService;
import com.basil.flow.service.workflow.EmsWorkflowInstanceService;
import com.basil.flow.common.enums.*;
import com.basil.flow.model.WorkflowNodeDTO;
import com.basil.flow.model.WorkflowSnapshotDTO;
import com.basil.flow.model.po.EmsWorkflowInstanceNodeHierarchyPO;
import com.basil.flow.model.po.EmsWorkflowInstanceNodeRecipientPO;
import com.basil.flow.model.po.EmsWorkflowInstancePO;
import com.basil.flow.mq.producer.FlowEngineMqProducer;
import com.basil.flow.service.workflow.*;
import com.basil.flow.common.permission.UserContext;
import com.basil.flow.common.redis.SequenceGenerator;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.stereotype.Component;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.TransactionTemplate;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * @Author luole
 * description:
 */
@Slf4j
@Component
public abstract class AbstractWorkflowNodeStrategy implements WorkflowNode, InitializingBean {
    @Resource
    private EmsWorkflowInstanceNodeService workflowInstanceNodeService;
    @Resource
    private EmsWorkflowInstanceNodeRecipientService nodeRecipientService;
    @Resource
    private SequenceGenerator sequenceGenerator;
    @Resource
    private EmsWorkflowInstanceService workflowInstanceService;
    @Resource
    private FlowEngineMqProducer flowEngineMqProducer;
    @Resource
    private PlatformTransactionManager transactionManager;

    private TransactionTemplate transactionTemplate;

    @PostConstruct
    public void initTxTemplate() {
        transactionTemplate = new TransactionTemplate(transactionManager);
        transactionTemplate.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
    }

    static Map<Integer, WorkflowNode> handlerMap = new ConcurrentHashMap<>();
    private static final ThreadLocal<WorkflowNodeDTO> NEXT_NODE_HOLDER = new ThreadLocal<>();



    /**
     * 执行
     *
     * @param node       节点信息
     * @param instancePO
     */
    public abstract void doExecute(EmsWorkflowInstancePO instancePO, WorkflowNodeDTO node);

    /**
     * 执行
     *
     * @param node       节点信息
     * @param instancePO
     */
    @Override
    public void execute(EmsWorkflowInstancePO instancePO, WorkflowNodeDTO node) {
        WorkflowNodeDTO currentNode = node;
        while (currentNode != null) {
            log.info("执行节点:instancePO={},node={}", instancePO, currentNode);
            NEXT_NODE_HOLDER.remove();
            WorkflowNode strategy = getStrategy(currentNode.getNodeType());
            if (strategy == null) {
                log.info("未找到节点处理方法:workflowInstanceCode={},workflowNodeDTO={}", instancePO.getWorkflowInstanceCode(), currentNode);
                throw new AppException(FlowErrorEnum.NODE_STRATEGY_NOT_FOUND);
            }
            AbstractWorkflowNodeStrategy nodeStrategy = (AbstractWorkflowNodeStrategy) strategy;
            WorkflowNodeDTO finalCurrentNode = currentNode;
            transactionTemplate.execute(status -> {
                nodeStrategy.beforeExecute(instancePO, finalCurrentNode);
                nodeStrategy.doExecute(instancePO, finalCurrentNode);
                nodeStrategy.afterExecute(instancePO, finalCurrentNode);
                return null;
            });

            currentNode = NEXT_NODE_HOLDER.get();
        }
        log.info("执行完成:instancePO={},node={}", instancePO, currentNode);

    }

    /**
     * 节点前置处理
     *
     * @param node       节点信息
     * @param instancePO
     */
    @Override
    public void beforeExecute(EmsWorkflowInstancePO instancePO, WorkflowNodeDTO node) {
        log.info("节点前置执行完成:instancePO={},node={}", instancePO, node);
        //更新实例节点状态为审批中
        workflowInstanceNodeService.updateStatus(instancePO.getWorkflowInstanceCode(), node.getWorkflowNodeCode(), WorkflowStatusEnum.APPROVING, DateUtil.date(), null);
    }

    /**
     * 节点执行完成
     *
     * @param node       节点信息
     * @param instancePO
     */
    @Override
    public void afterExecute(EmsWorkflowInstancePO instancePO, WorkflowNodeDTO node) {
        log.info("节点后置执行完成:instancePO={},node={}", instancePO, node);
    }

    /**
     * 获取下一个节点
     *
     * @param instancePO
     * @param workflowNodeCode
     * @return
     */
    @Override
    public WorkflowNodeDTO getNextNode(EmsWorkflowInstancePO instancePO, String workflowNodeCode) {
        log.info("获取下一个节点:instancePO={},workflowNodeCode={}", instancePO, workflowNodeCode);
        List<WorkflowNodeDTO> workflowNodeDTOS = JSONUtil.toBean(instancePO.getWorkflowSnapshot(), WorkflowSnapshotDTO.class).getWorkflowNodeList();
        //取节点列表中节点中当前节点之后的最小节点
        return workflowNodeDTOS.stream().filter(node -> node.getSerialNum() > instancePO.getCurrentSerialNum()).min(Comparator.comparing(WorkflowNodeDTO::getSerialNum)).orElse(null);
    }

    protected void createInstanceNodeNoApproveRecipient(String workflowInstanceCode, String associationCode, WorkflowNodeDTO workflowNodeDTO, List<EmsWorkflowInstanceNodeHierarchyPO> noApproveNodeHierarchyList) {
        log.info("创建审批流程无审批人自动通过的审批事项信息:workflowInstanceCode={},associationCode={},workflowNodeCode={},noApproveNodeHierarchyList={}", workflowInstanceCode, associationCode, workflowNodeDTO.getWorkflowNodeCode(), noApproveNodeHierarchyList);
        List<EmsWorkflowInstanceNodeRecipientPO> instanceNodeRecipientPOList = new java.util.ArrayList<>();
        noApproveNodeHierarchyList.forEach(nodeHierarchy -> {
            EmsWorkflowInstanceNodeRecipientPO instanceNodeRecipientPO = new EmsWorkflowInstanceNodeRecipientPO();
            instanceNodeRecipientPO.setWorkflowInstanceCode(workflowInstanceCode);
            instanceNodeRecipientPO.setAssociationCode(associationCode);
            instanceNodeRecipientPO.setHierarchyCode(nodeHierarchy.getHierarchyCode());
            instanceNodeRecipientPO.setWorkflowNodeCode(nodeHierarchy.getWorkflowNodeCode());
            instanceNodeRecipientPO.setApprovalUserCode(CommonConstant.SYSTEM);
            instanceNodeRecipientPO.setApprovalUserName(CommonConstant.SYSTEM);
            instanceNodeRecipientPO.setRecipientCode(sequenceGenerator.getIncreaseSeq(SequenceEnum.WORKFLOW_INSTANCE_NODE_RECIPIENT_CODE));
            instanceNodeRecipientPO.setRecipientType(workflowNodeDTO.getRecipientType());
            instanceNodeRecipientPO.setStatus(WorkflowStatusEnum.SYSTEM_APPROVED.getCode());
            instanceNodeRecipientPO.setApprovalMethod(ApprovalMethodEnum.AUTO.getCode());
            instanceNodeRecipientPO.setApprovalOpinion("审批节点账户不存在，系统自动审核通过");
            instanceNodeRecipientPO.setApprovalTime(new Date());
            instanceNodeRecipientPO.setArriveTime(new Date());
            instanceNodeRecipientPO.setNodeType(workflowNodeDTO.getNodeType());
            instanceNodeRecipientPO.setRemark("审批节点账户未找到，系统自动审核通过");
            instanceNodeRecipientPO.setCreator(UserContext.getUser().getUserCode());
            instanceNodeRecipientPO.setGmtCreate(new Date());
            instanceNodeRecipientPOList.add(instanceNodeRecipientPO);
        });
        nodeRecipientService.saveBatch(instanceNodeRecipientPOList);
    }

    protected void createInstanceNodeAutoPassRecipient(String workflowInstanceCode, String associationCode, WorkflowNodeDTO workflowNodeDTO, List<EmsWorkflowInstanceNodeHierarchyPO> autoPassNodeHierarchyList) {
        log.info("创建审批流程节点审批事项:workflowInstanceCode={},associationCode={},workflowNodeCode={},autoPassNodeHierarchyList={}", workflowInstanceCode, associationCode, workflowNodeDTO.getWorkflowNodeCode(), autoPassNodeHierarchyList);
        List<EmsWorkflowInstanceNodeRecipientPO> instanceNodeRecipientPOList = new java.util.ArrayList<>();
        autoPassNodeHierarchyList.forEach(nodeHierarchy -> {
            if (ObjectUtil.isNotEmpty(nodeHierarchy.getApprovalUserCode())) {
                List<String> approvalUserCodeList = Arrays.asList(nodeHierarchy.getApprovalUserCode().split(","));

                AccountQueryService accountQueryService = SpringUtil.getBean(AccountQueryService.class);
                List<AccountDTO> accountListDTOList = accountQueryService.listAccountsByCodes(approvalUserCodeList);

                Map<String, AccountDTO> accountListDTOMap = accountListDTOList.stream().collect(Collectors.toMap(AccountDTO::getAccountCode, accountListDTO -> accountListDTO));

                for (String approvalUserCode : approvalUserCodeList) {
                    AccountDTO accountListDTO = accountListDTOMap.get(approvalUserCode);
                    EmsWorkflowInstanceNodeRecipientPO instanceNodeRecipientPO = new EmsWorkflowInstanceNodeRecipientPO();
                    instanceNodeRecipientPO.setWorkflowInstanceCode(workflowInstanceCode);
                    instanceNodeRecipientPO.setAssociationCode(associationCode);
                    instanceNodeRecipientPO.setHierarchyCode(nodeHierarchy.getHierarchyCode());
                    instanceNodeRecipientPO.setWorkflowNodeCode(nodeHierarchy.getWorkflowNodeCode());
                    instanceNodeRecipientPO.setApprovalUserCode(approvalUserCode);
                    if (accountListDTO != null) {
                        instanceNodeRecipientPO.setApprovalUserName(accountListDTO.getEmployeeName());
                    }
                    instanceNodeRecipientPO.setRecipientCode(sequenceGenerator.getIncreaseSeq(SequenceEnum.WORKFLOW_INSTANCE_NODE_RECIPIENT_CODE));
                    instanceNodeRecipientPO.setRecipientType(workflowNodeDTO.getRecipientType());
                    if (WorkflowNodeTypeEnum.START.getCode().equals(workflowNodeDTO.getNodeType())) {
                        log.info("头节点用系统代通过，workflowNodeCode={}", workflowNodeDTO.getWorkflowNodeCode());
                        instanceNodeRecipientPO.setStatus(WorkflowStatusEnum.SYSTEM_APPROVED.getCode());
                        instanceNodeRecipientPO.setRemark("头节点，系统代自动审批通过");
                    } else if (WorkflowNodeTypeEnum.NOTIFY.getCode().equals(workflowNodeDTO.getNodeType()) ||
                            accountListDTO == null || YesOrNoEnum.NO.getValue().equals(accountListDTO.getActiveStatus()) || YesOrNoEnum.NO.getValue().equals(accountListDTO.getStatus())) {
                        log.info("抄送节点或者账号异常节点用系统代通过，workflowNodeCode={}", workflowNodeDTO.getWorkflowNodeCode());
                        instanceNodeRecipientPO.setStatus(WorkflowStatusEnum.SYSTEM_APPROVED.getCode());
                        instanceNodeRecipientPO.setRemark("审批账号异常或抄送节点，系统代自动审批通过");
                    } else {
                        instanceNodeRecipientPO.setStatus(WorkflowStatusEnum.APPROVED.getCode());
                        instanceNodeRecipientPO.setRemark("节点自动审批通过");
                    }
                    instanceNodeRecipientPO.setApprovalTime(new Date());
                    instanceNodeRecipientPO.setApprovalMethod(ApprovalMethodEnum.AUTO.getCode());
                    instanceNodeRecipientPO.setArriveTime(new Date());
                    instanceNodeRecipientPO.setNodeType(workflowNodeDTO.getNodeType());
                    instanceNodeRecipientPO.setCreator(UserContext.getUser().getUserCode());
                    instanceNodeRecipientPO.setGmtCreate(new Date());
                    instanceNodeRecipientPOList.add(instanceNodeRecipientPO);
                }
            }
        });
        nodeRecipientService.saveBatch(instanceNodeRecipientPOList);
    }

    protected void createInstanceNodeRecipient(String workflowInstanceCode, String associationCode, WorkflowNodeDTO workflowNodeDTO, List<EmsWorkflowInstanceNodeHierarchyPO> nodeHierarchyList) {
        log.info("创建审批流程节点审批事项:workflowInstanceCode={},associationCode={},workflowNodeCode={},nodeHierarchyList={}", workflowInstanceCode, associationCode, workflowNodeDTO.getWorkflowNodeCode(), nodeHierarchyList);
        List<EmsWorkflowInstanceNodeRecipientPO> instanceNodeRecipientPOList = new java.util.ArrayList<>();
        for (EmsWorkflowInstanceNodeHierarchyPO instanceNodeHierarchyPO : nodeHierarchyList) {
            if (ObjectUtil.isEmpty(instanceNodeHierarchyPO.getApprovalUserCode())) {
                log.info("审批层次无审批人跳过创建审批事项，{}", instanceNodeHierarchyPO);
                continue;
            }
            List<String> approvalUserCodeList = Arrays.asList(instanceNodeHierarchyPO.getApprovalUserCode().split(","));
            AccountQueryService accountQueryService = SpringUtil.getBean(AccountQueryService.class);
            List<AccountDTO> accountListDTOList = accountQueryService.listAccountsByCodes(approvalUserCodeList);

            Map<String, AccountDTO> accountListDTOMap = accountListDTOList.stream().collect(Collectors.toMap(AccountDTO::getAccountCode, accountListDTO -> accountListDTO));
            for (String approvalUserCode : approvalUserCodeList) {
                log.info("创建用户审批流程节点审批事项:workflowInstanceCode={},associationCode={},workflowNodeCode={},approvalUserCode={}", workflowInstanceCode, associationCode, workflowNodeDTO.getWorkflowNodeCode(), approvalUserCode);
                EmsWorkflowInstanceNodeRecipientPO instanceNodeRecipientPO = new EmsWorkflowInstanceNodeRecipientPO();
                instanceNodeRecipientPO.setWorkflowInstanceCode(workflowInstanceCode);
                instanceNodeRecipientPO.setAssociationCode(associationCode);
                instanceNodeRecipientPO.setHierarchyCode(instanceNodeHierarchyPO.getHierarchyCode());
                instanceNodeRecipientPO.setWorkflowNodeCode(instanceNodeHierarchyPO.getWorkflowNodeCode());
                instanceNodeRecipientPO.setApprovalUserCode(approvalUserCode);

                instanceNodeRecipientPO.setArriveTime(new Date());
                instanceNodeRecipientPO.setNodeType(workflowNodeDTO.getNodeType());
                instanceNodeRecipientPO.setCreator(UserContext.getUser().getUserCode());
                instanceNodeRecipientPO.setGmtCreate(new Date());
                instanceNodeRecipientPO.setRecipientCode(sequenceGenerator.getIncreaseSeq(SequenceEnum.WORKFLOW_INSTANCE_NODE_RECIPIENT_CODE));
                instanceNodeRecipientPO.setRecipientType(workflowNodeDTO.getRecipientType());
                AccountDTO   accountListDTO = accountListDTOMap.get(approvalUserCode);
                if (accountListDTO == null || YesOrNoEnum.NO.getValue().equals(accountListDTO.getActiveStatus()) || YesOrNoEnum.NO.getValue().equals(accountListDTO.getStatus())) {
                    log.info("审批人账户不存在或已离职,按未找到审批人处理（自动通过，处理意见：未找到审批人），approvalUserCode={}，accountListDTO={}", approvalUserCode, accountListDTO);
                    if (accountListDTO != null) {
                        instanceNodeRecipientPO.setApprovalUserName(accountListDTO.getEmployeeName());
                    }
                    instanceNodeRecipientPO.setApprovalMethod(ApprovalMethodEnum.AUTO.getCode());
                    instanceNodeRecipientPO.setStatus(WorkflowStatusEnum.SYSTEM_APPROVED.getCode());
                    instanceNodeRecipientPO.setApprovalOpinion("审批节点账户不存在，系统自动审核通过");
                    instanceNodeRecipientPO.setApprovalTime(new Date());
                    instanceNodeRecipientPO.setRemark("审批节点账户不存在或状态异常，系统自动审核通过");
                    instanceNodeRecipientPOList.add(instanceNodeRecipientPO);
                    continue;
                }

                instanceNodeRecipientPO.setApprovalUserName(accountListDTO.getEmployeeName());
                instanceNodeRecipientPO.setStatus(WorkflowStatusEnum.APPROVING.getCode());
                instanceNodeRecipientPOList.add(instanceNodeRecipientPO);
            }
        }
        nodeRecipientService.saveBatch(instanceNodeRecipientPOList);
    }

    protected void endWorkflowInstance(EmsWorkflowInstancePO instancePO, WorkflowNodeDTO node) {
        log.info("结束审批流程:workflowInstanceCode={}", instancePO.getWorkflowInstanceCode());
        workflowInstanceService.endWorkflowInstance(instancePO.getWorkflowInstanceCode(), WorkflowStatusEnum.FINISHED.getCode(), "");
        //发送审批结束mq通知
        flowEngineMqProducer.sendWorkflowFinishedMq(instancePO.getWorkflowInstanceCode(), WorkflowStatusEnum.FINISHED);
    }

    protected void jumpNextNode(EmsWorkflowInstancePO instancePO, WorkflowNodeDTO node) {
        log.info("跳转下一节点:workflowInstanceCode={},node={}", instancePO.getWorkflowInstanceCode(), node);
        //更新实例节点状态为已审批
        workflowInstanceNodeService.updateStatus(instancePO.getWorkflowInstanceCode(), node.getWorkflowNodeCode(), WorkflowStatusEnum.APPROVED, null, DateUtil.date());

        WorkflowNodeDTO nextNode = getNextNode(instancePO, node.getWorkflowNodeCode());
        if (nextNode == null) {
            endWorkflowInstance(instancePO, node);
            return;  // NEXT_NODE_HOLDER 没被设置 → 循环结束
        }

        instancePO.setCurrentSerialNum(nextNode.getSerialNum());
        workflowInstanceService.updateById(instancePO);
        NEXT_NODE_HOLDER.set(nextNode);  // ← 告诉 execute 循环继续处理下一个节点
    }


    /**
     * 策略获取
     */
    public static WorkflowNode getStrategy(Integer code) {
        WorkflowNode handler = handlerMap.get(code);
        if (handler == null) {
            return null;
        }
        return handler;
    }

    /**
     * 子类包名
     */
    public static <T extends WorkflowNode> void put(Integer code, T obj) {
        handlerMap.put(code, obj);
    }
}
