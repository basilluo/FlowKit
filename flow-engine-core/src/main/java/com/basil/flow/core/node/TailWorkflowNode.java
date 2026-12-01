package com.basil.flow.core.node;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.ObjectUtil;
import com.basil.flow.common.constants.CommonConstant;
import com.basil.flow.common.enums.WorkflowNodeTypeEnum;
import com.basil.flow.common.enums.WorkflowSendOaEventTypeEnum;
import com.basil.flow.common.enums.WorkflowStatusEnum;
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
import java.util.List;
import java.util.stream.Collectors;

/**
 * @Author luole
 * description:
 */
@Component
@Slf4j
public class TailWorkflowNode extends AbstractWorkflowNodeStrategy {
    @Resource
    private EmsWorkflowInstanceService workflowInstanceService;
    @Resource
    private FlowEngineMqProducer flowEngineMqProducer;
    @Resource
    private EmsWorkflowInstanceNodeService workflowInstanceNodeService;
    @Resource
    private EmsWorkflowInstanceNodeHierarchyService nodeHierarchyService;
    @Resource
    private EmsWorkflowInstanceNodeRecipientService nodeRecipientService;

    @Override
    public void doExecute(EmsWorkflowInstancePO instancePO, WorkflowNodeDTO node) {
        log.info("审批流程(尾节点):workflowInstanceCode={},nodeCode={}", instancePO.getWorkflowInstanceCode(), node.getWorkflowNodeCode());
        //更新实例节点状态为已审批
        workflowInstanceNodeService.updateStatus(instancePO.getWorkflowInstanceCode(), node.getWorkflowNodeCode(), WorkflowStatusEnum.APPROVED, null, DateUtil.date());
        List<EmsWorkflowInstanceNodeHierarchyPO> nodeHierarchyList = nodeHierarchyService.getByNodeCode(instancePO.getWorkflowInstanceCode(), node.getWorkflowNodeCode());
        if (ObjectUtil.isNotEmpty(nodeHierarchyList)) {
            log.info("审批流程:workflowInstanceCode={},nodeCode={},自动通过节点，生成自动通过的审批事项", instancePO.getWorkflowInstanceCode(), node.getWorkflowNodeCode());
            createInstanceNodeAutoPassRecipient(instancePO.getWorkflowInstanceCode(), instancePO.getAssociationCode(), node, nodeHierarchyList);
        }
        workflowInstanceService.endWorkflowInstance(instancePO.getWorkflowInstanceCode(), WorkflowStatusEnum.FINISHED.getCode(), "");
        //发送审批结束mq通知
        log.info("结束审批流程:workflowInstanceCode={}", instancePO.getWorkflowInstanceCode());
        flowEngineMqProducer.sendWorkflowFinishedMq(instancePO.getWorkflowInstanceCode(), WorkflowStatusEnum.FINISHED);
    }

    @Override
    public void afterPropertiesSet() throws Exception {
        put(WorkflowNodeTypeEnum.END.getCode(), this);
    }

    @Override
    public void afterExecute(EmsWorkflowInstancePO instancePO, WorkflowNodeDTO node) {
        log.info("节点执行后置处理:instancePO={},node={}", instancePO, node);
        //尾节点处理结束后审批流程结束，找出流程中的所有审批人员，推送一条流程办结消息到oa
        List<EmsWorkflowInstanceNodeRecipientPO> recipientPOList = nodeRecipientService.getByInstanceCode(instancePO.getWorkflowInstanceCode());
        if (ObjectUtil.isEmpty(recipientPOList)) {
            return;
        }
        List<String> userCodeList = recipientPOList.stream().map(EmsWorkflowInstanceNodeRecipientPO::getApprovalUserCode).filter(approvalUserCode -> !CommonConstant.SYSTEM.equals(approvalUserCode)).collect(Collectors.toList());
        String userCodeStr = String.join(",", userCodeList);
        flowEngineMqProducer.sendOaEvent(instancePO.getWorkflowCode(), instancePO.getWorkflowInstanceCode(), node.getWorkflowNodeCode(), WorkflowSendOaEventTypeEnum.WORKFLOW_FINISH, userCodeStr);
    }
}
