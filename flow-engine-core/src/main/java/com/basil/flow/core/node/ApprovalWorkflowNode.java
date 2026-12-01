package com.basil.flow.core.node;

import cn.hutool.core.util.ObjectUtil;
import com.basil.flow.common.constants.CommonConstant;
import com.basil.flow.common.enums.WorkflowNodeTypeEnum;
import com.basil.flow.common.enums.WorkflowRecipientTypeEnum;
import com.basil.flow.common.enums.WorkflowSendOaEventTypeEnum;
import com.basil.flow.common.enums.YesOrNoEnum;
import com.basil.flow.model.WorkflowNodeDTO;
import com.basil.flow.model.po.EmsWorkflowInstanceNodeHierarchyPO;
import com.basil.flow.model.po.EmsWorkflowInstanceNodeRecipientPO;
import com.basil.flow.model.po.EmsWorkflowInstancePO;
import com.basil.flow.mq.producer.FlowEngineMqProducer;
import com.basil.flow.service.workflow.EmsWorkflowInstanceNodeHierarchyService;
import com.basil.flow.service.workflow.EmsWorkflowInstanceNodeRecipientService;
import com.basil.flow.service.workflow.EmsWorkflowInstanceNodeService;
import com.basil.flow.service.workflow.EmsWorkflowInstanceService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @Author luole
 * description:
 */
@Component
@Slf4j
public class ApprovalWorkflowNode extends AbstractWorkflowNodeStrategy {

    @Resource
    private EmsWorkflowInstanceNodeHierarchyService nodeHierarchyService;
    @Resource
    private EmsWorkflowInstanceNodeService workflowInstanceNodeService;
    @Resource
    private EmsWorkflowInstanceNodeRecipientService nodeRecipientService;
    @Resource
    private EmsWorkflowInstanceService workflowInstanceService;
    @Resource
    private FlowEngineMqProducer flowEngineMqProducer;

    @Override
    public void doExecute(EmsWorkflowInstancePO instancePO, WorkflowNodeDTO node) {
        log.info("审批流程:workflowInstanceCode={},nodeCode={}", instancePO.getWorkflowInstanceCode(), node.getWorkflowNodeCode());
        //判断当前节点是否为结束节点
        if (WorkflowNodeTypeEnum.END.getCode().equals(node.getNodeType())) {
            log.info("结束审批流程:workflowInstanceCode={}", instancePO.getWorkflowInstanceCode());
            endWorkflowInstance(instancePO, node);
            return;
        }
        //判断节点接收类型
        if (WorkflowRecipientTypeEnum.AUTO_PASS.getCode().equals(node.getRecipientType())) {
            //自动通过
            log.info("审批流程:workflowInstanceCode={},nodeCode={},自动通过", instancePO.getWorkflowInstanceCode(), node.getWorkflowNodeCode());
            List<EmsWorkflowInstanceNodeHierarchyPO> nodeHierarchyList = nodeHierarchyService.getByNodeCode(instancePO.getWorkflowInstanceCode(), node.getWorkflowNodeCode());
            if (ObjectUtil.isNotEmpty(nodeHierarchyList)) {
                log.info("审批流程:workflowInstanceCode={},nodeCode={},自动通过节点，生成自动通过的审批事项", instancePO.getWorkflowInstanceCode(), node.getWorkflowNodeCode());
                createInstanceNodeAutoPassRecipient(instancePO.getWorkflowInstanceCode(), instancePO.getAssociationCode(), node, nodeHierarchyList);
            }
            //更新该节点审批层次为已生成审批事项
            nodeHierarchyService.setNodeHasPosted(instancePO.getWorkflowInstanceCode(), node.getWorkflowNodeCode());
            jumpNextNode(instancePO, node);
        } else {
            log.info("获取节点审批层次信息:workflowInstanceCode={},开始节点:{}", instancePO.getWorkflowInstanceCode(), node.getWorkflowNodeCode());
            List<EmsWorkflowInstanceNodeHierarchyPO> nodeHierarchyList = nodeHierarchyService.getByNodeCode(instancePO.getWorkflowInstanceCode(), node.getWorkflowNodeCode());
            if (ObjectUtil.isEmpty(nodeHierarchyList)) {
                log.info("审批流程:workflowInstanceCode={},nodeCode={},无节点审批层次信息,跳过该节点", instancePO.getWorkflowInstanceCode(), node.getWorkflowNodeCode());
                jumpNextNode(instancePO, node);
                return;
            }
            //过滤出审批人为空的审批层次，这部分需要自动通过，审批人为系统，意见为"审批节点账户不存在，系统自动审核通过"
            List<EmsWorkflowInstanceNodeHierarchyPO> noApprovalNodeHierarchyList = nodeHierarchyList.stream().filter(nodeHierarchy -> ObjectUtil.isEmpty(nodeHierarchy.getApprovalUserCode())).collect(Collectors.toList());
            List<String> noApprovalNodeHierarchyCodeList = noApprovalNodeHierarchyList.stream().map(EmsWorkflowInstanceNodeHierarchyPO::getHierarchyCode).collect(Collectors.toList());
            if (ObjectUtil.isNotEmpty(noApprovalNodeHierarchyCodeList)) {
                log.info("审批流程:workflowInstanceCode={},nodeCode={},节点审批层次无审批人信息,自动通过", instancePO.getWorkflowInstanceCode(), node.getWorkflowNodeCode());
                createInstanceNodeNoApproveRecipient(instancePO.getWorkflowInstanceCode(), instancePO.getAssociationCode(), node, noApprovalNodeHierarchyList);
            }
            //过滤出正常生成审批事项审批层次
            List<EmsWorkflowInstanceNodeHierarchyPO> normalNodeHierarchyList = nodeHierarchyList.stream().filter(nodeHierarchy -> !noApprovalNodeHierarchyCodeList.contains(nodeHierarchy.getHierarchyCode())).collect(Collectors.toList());
            log.info("创建审批流程审批事项信息:workflowInstanceCode={},workflowNodeCode={},nodeHierarchyList={}", instancePO.getWorkflowInstanceCode(), node.getWorkflowNodeCode(), nodeHierarchyList);
            if (ObjectUtil.isNotEmpty(normalNodeHierarchyList)) {
                createInstanceNodeRecipient(instancePO.getWorkflowInstanceCode(), instancePO.getAssociationCode(), node, normalNodeHierarchyList);
            }
            //更新审批层次为已生成审批事项
            nodeHierarchyList.forEach(nodeHierarchy -> {
                nodeHierarchy.setPostedFlag(YesOrNoEnum.YES.getValue());
                nodeHierarchy.setGmtModified(new Date());
            });
            nodeHierarchyService.updateBatchById(nodeHierarchyList);
            //判断该节点是否存在需要手动审批的事项（因为可能存在运行时什么审批账户离职情况，这部分需要自动通过）
            List<EmsWorkflowInstanceNodeRecipientPO> approvingRecipientPOList = nodeRecipientService.getApprovingListByInstanceAndNodeCode(instancePO.getWorkflowInstanceCode(), node.getWorkflowNodeCode());
            if (ObjectUtil.isEmpty(approvingRecipientPOList)) {
                //如果不存在需要手动审批的事项，则说明该节点已全部通过
                log.info("审批流程:workflowInstanceCode={},nodeCode={},该节点未找到审批人,系统自动审核通过", instancePO.getWorkflowInstanceCode(), node.getWorkflowNodeCode());
                //如果没有正常生成审批事项，则说明该节点未找到审批人，全都将设置系统自动审核通过，节点也为通过
                jumpNextNode(instancePO, node);
            }
        }
    }



    @Override
    public void afterPropertiesSet() throws Exception {
        put(WorkflowNodeTypeEnum.APPROVAL.getCode(), this);
    }

    @Override
    public void afterExecute(EmsWorkflowInstancePO instancePO, WorkflowNodeDTO node) {
        log.info("节点执行后置处理:instancePO={},node={}", instancePO, node);
        //生成节点推送oa待办任务
        //查询出该节点待办任务
        List<EmsWorkflowInstanceNodeRecipientPO> recipientPOList = nodeRecipientService.getByInstanceAndNodeCode(instancePO.getWorkflowInstanceCode(), node.getWorkflowNodeCode());
        if (ObjectUtil.isEmpty(recipientPOList)) {
            return;
        }
        List<String> userCodeList = recipientPOList.stream().map(EmsWorkflowInstanceNodeRecipientPO::getApprovalUserCode).filter(approvalUserCode -> !CommonConstant.SYSTEM.equals(approvalUserCode)).collect(Collectors.toList());
        String userCodeStr = String.join(",", userCodeList);
        flowEngineMqProducer.sendOaEvent(instancePO.getWorkflowCode(), instancePO.getWorkflowInstanceCode(), node.getWorkflowNodeCode(), WorkflowSendOaEventTypeEnum.APPROVAL_TODO, userCodeStr);
    }
}
