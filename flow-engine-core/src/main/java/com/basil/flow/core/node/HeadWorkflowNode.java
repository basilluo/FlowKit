package com.basil.flow.core.node;

import cn.hutool.core.util.ObjectUtil;
import com.basil.flow.common.enums.WorkflowNodeTypeEnum;
import com.basil.flow.common.enums.WorkflowSendOaEventTypeEnum;
import com.basil.flow.model.WorkflowNodeDTO;
import com.basil.flow.model.po.EmsWorkflowInstanceNodeHierarchyPO;
import com.basil.flow.model.po.EmsWorkflowInstanceNodeRecipientPO;
import com.basil.flow.model.po.EmsWorkflowInstancePO;
import com.basil.flow.mq.producer.FlowEngineMqProducer;
import com.basil.flow.service.workflow.*;
import com.basil.flow.service.workflow.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;

/**
 * @Author luole
 * description:
 */
@Component
@Slf4j
public class HeadWorkflowNode extends AbstractWorkflowNodeStrategy {
    @Resource
    private EmsWorkflowInstanceNodeHierarchyService nodeHierarchyService;
    @Resource
    private EmsWorkflowInstanceService workflowInstanceService;
    @Resource
    private EmsWorkflowInstanceNodeService workflowInstanceNodeService;
    @Resource
    private FlowEngineMqProducer flowEngineMqProducer;
    @Resource
    private EmsWorkflowInstanceNodeRecipientService nodeRecipientService;
    @Resource
    private EmsWorkflowLogService workflowLogService;

    @Override
    public void doExecute(EmsWorkflowInstancePO instancePO, WorkflowNodeDTO node) {
        log.info("审批流程（头节点）:workflowInstanceCode={},nodeCode={}", instancePO.getWorkflowInstanceCode(), node.getWorkflowNodeCode());
        //判断节点接收类型（头节点一般设置为自审批，且自动通过）
        List<EmsWorkflowInstanceNodeHierarchyPO> nodeHierarchyList = nodeHierarchyService.getByNodeCode(instancePO.getWorkflowInstanceCode(), node.getWorkflowNodeCode());
        if (ObjectUtil.isNotEmpty(nodeHierarchyList)) {
            log.info("审批流程:workflowInstanceCode={},nodeCode={},自动通过节点，生成自动通过的审批事项", instancePO.getWorkflowInstanceCode(), node.getWorkflowNodeCode());
            createInstanceNodeAutoPassRecipient(instancePO.getWorkflowInstanceCode(), instancePO.getAssociationCode(), node, nodeHierarchyList);
        }
        //处理头节点审批层次为已生成事项
        nodeHierarchyService.setNodeHasPosted(instancePO.getWorkflowInstanceCode(), node.getWorkflowNodeCode());
        log.info("审批流程:workflowInstanceCode={},nodeCode={},自动通过", instancePO.getWorkflowInstanceCode(), node.getWorkflowNodeCode());
        jumpNextNode(instancePO, node);
    }

    @Override
    public void afterExecute(EmsWorkflowInstancePO instancePO, WorkflowNodeDTO node) {
        log.info("节点执行后置处理:instancePO={},node={}", instancePO, node);
        //生成节点推送oa我的申请任务（因为oa没有我的申请消息接口推送，所以，需要将头节点上的提交人推一条待办消息过去，会出现在oa的我的请求tab下）
        List<EmsWorkflowInstanceNodeRecipientPO> recipientPOList = nodeRecipientService.getByInstanceAndNodeCode(instancePO.getWorkflowInstanceCode(), node.getWorkflowNodeCode());
        //头节点只会有一个审批人那就是提交人自己，所以只需要取第一个审批事项就行
        if (ObjectUtil.isEmpty(recipientPOList)) {
            return;
        }
        EmsWorkflowInstanceNodeRecipientPO recipientPO = recipientPOList.get(0);
        flowEngineMqProducer.sendOaEvent(instancePO.getWorkflowCode(), instancePO.getWorkflowInstanceCode(), node.getWorkflowNodeCode(), WorkflowSendOaEventTypeEnum.APPROVAL_TODO, recipientPO.getApprovalUserCode());
    }

    @Override
    public void afterPropertiesSet() throws Exception {
        put(WorkflowNodeTypeEnum.START.getCode(), this);
    }
}
