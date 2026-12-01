package com.basil.flow.core.node;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.basil.flow.common.constants.CommonConstant;
import com.basil.flow.common.enums.WorkflowNodeTypeEnum;
import com.basil.flow.common.enums.WorkflowSendOaEventTypeEnum;
import com.basil.flow.common.enums.WorkflowStatusEnum;
import com.basil.flow.common.enums.YesOrNoEnum;
import com.basil.flow.model.WorkflowNodeDTO;
import com.basil.flow.model.po.EmsWorkflowInstanceNodeHierarchyPO;
import com.basil.flow.model.po.EmsWorkflowInstancePO;
import com.basil.flow.model.po.EmsWorkflowNotifyRecordPO;
import com.basil.flow.mq.producer.FlowEngineMqProducer;
import com.basil.flow.service.workflow.EmsWorkflowInstanceNodeHierarchyService;
import com.basil.flow.service.workflow.EmsWorkflowInstanceNodeService;
import com.basil.flow.service.workflow.EmsWorkflowInstanceService;
import com.basil.flow.service.workflow.EmsWorkflowNotifyRecordService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @Author luole
 * description:
 */
@Component
@Slf4j
public class NotifyWorkflowNode extends AbstractWorkflowNodeStrategy {
    @Resource
    private EmsWorkflowNotifyRecordService notifyRecordService;
    @Resource
    private EmsWorkflowInstanceNodeHierarchyService nodeHierarchyService;
    @Resource
    private EmsWorkflowInstanceService workflowInstanceService;
    @Resource
    private FlowEngineMqProducer flowEngineMqProducer;
    @Resource
    private EmsWorkflowInstanceNodeService workflowInstanceNodeService;

    @Override
    public void doExecute(EmsWorkflowInstancePO instancePO, WorkflowNodeDTO node) {
        log.info("审批流程（抄送）:workflowInstanceCode={},nodeCode={}", instancePO.getWorkflowInstanceCode(), node.getWorkflowNodeCode());
        //判断当前节点是否为结束节点
        if (WorkflowNodeTypeEnum.END.getCode().equals(node.getNodeType())) {
            log.info("结束审批流程:workflowInstanceCode={}", instancePO.getWorkflowInstanceCode());
            workflowInstanceService.endWorkflowInstance(instancePO.getWorkflowInstanceCode(), WorkflowStatusEnum.FINISHED.getCode(), "");
            //发送审批结束mq通知
            flowEngineMqProducer.sendWorkflowFinishedMq(instancePO.getWorkflowInstanceCode(), WorkflowStatusEnum.FINISHED);
            return;
        }
        //抄送节点自动通过
        log.info("获取节点审批层次信息:workflowInstanceCode={},节点:{}", instancePO.getWorkflowInstanceCode(), node.getWorkflowNodeCode());
        List<EmsWorkflowInstanceNodeHierarchyPO> nodeHierarchyList = nodeHierarchyService.getByNodeCode(instancePO.getWorkflowInstanceCode(), node.getWorkflowNodeCode());
        if (ObjectUtil.isEmpty(nodeHierarchyList)) {
            log.info("审批流程（抄送）:workflowInstanceCode={},nodeCode={},无节点审批层次信息,跳过该节点", instancePO.getWorkflowInstanceCode(), node.getWorkflowNodeCode());
        } else {
            log.info("审批流程:workflowInstanceCode={},nodeCode={},自动通过节点，生成自动通过的审批事项", instancePO.getWorkflowInstanceCode(), node.getWorkflowNodeCode());
            createInstanceNodeAutoPassRecipient(instancePO.getWorkflowInstanceCode(), instancePO.getAssociationCode(), node, nodeHierarchyList);
            log.info("创建审批流程审批抄送信息");
            createInstanceNodeNotify(instancePO.getWorkflowInstanceCode(), instancePO.getAssociationCode(), node, nodeHierarchyList);
            //更新审批层次为已生成审批事项
            nodeHierarchyList.forEach(nodeHierarchy -> {
                nodeHierarchy.setPostedFlag(YesOrNoEnum.YES.getValue());
                nodeHierarchy.setGmtModified(new Date());
            });
            nodeHierarchyService.updateBatchById(nodeHierarchyList);
        }
        //自动通过
        log.info("审批流程（抄送）:workflowInstanceCode={},nodeCode={},自动通过", instancePO.getWorkflowInstanceCode(), node.getWorkflowNodeCode());
        jumpNextNode(instancePO, node);
    }

    private void createInstanceNodeNotify(String workflowInstanceCode, String associationCode, WorkflowNodeDTO workflowNodeDTO, List<EmsWorkflowInstanceNodeHierarchyPO> nodeHierarchyList) {
        log.info("创建审批流程节点抄送通知:workflowInstanceCode={},associationCode={},workflowNodeCode={},nodeHierarchyList={}", workflowInstanceCode, associationCode, workflowNodeDTO, nodeHierarchyList);
        List<EmsWorkflowNotifyRecordPO> notifyRecordPOS = new java.util.ArrayList<>();
        for (EmsWorkflowInstanceNodeHierarchyPO instanceNodeHierarchyPO : nodeHierarchyList) {
            if (ObjectUtil.isEmpty(instanceNodeHierarchyPO.getApprovalUserCode())) {
                log.info("审批流程（抄送）:workflowInstanceCode={},nodeCode={},无抄送人，跳过", workflowInstanceCode, workflowNodeDTO.getWorkflowNodeCode());
                continue;
            }
            List<String> notifyList = Arrays.asList(StringUtils.split(instanceNodeHierarchyPO.getApprovalUserCode(), ","));
            for (String notifyUserCode : notifyList) {
                EmsWorkflowNotifyRecordPO instanceNodeNotifyPO = new EmsWorkflowNotifyRecordPO();
                instanceNodeNotifyPO.setWorkflowCode(workflowNodeDTO.getWorkflowCode());
                instanceNodeNotifyPO.setWorkflowInstanceCode(workflowInstanceCode);
                instanceNodeNotifyPO.setAssociationCode(associationCode);
                instanceNodeNotifyPO.setWorkflowNodeCode(instanceNodeHierarchyPO.getWorkflowNodeCode());
                instanceNodeNotifyPO.setNotifyStatus(YesOrNoEnum.YES.getValue());
                instanceNodeNotifyPO.setNotifyUserCode(notifyUserCode);
                instanceNodeNotifyPO.setNotifyUserName("");
                instanceNodeNotifyPO.setNotifyTime(new Date());
                instanceNodeNotifyPO.setCreator("system");
                instanceNodeNotifyPO.setGmtCreate(new Date());
                notifyRecordPOS.add(instanceNodeNotifyPO);
            }
        }
        notifyRecordService.saveBatch(notifyRecordPOS);
    }


    @Override
    public void afterPropertiesSet() throws Exception {
        put(WorkflowNodeTypeEnum.NOTIFY.getCode(), this);
    }

    @Override
    public void afterExecute(EmsWorkflowInstancePO instancePO, WorkflowNodeDTO node) {
        log.info("节点执行后置处理:instancePO={},node={}", instancePO, node);
        //生成节点推送oa待办任务
        //找出所有节点抄送任务
        List<EmsWorkflowNotifyRecordPO> notifyRecordPOList = notifyRecordService.getByInstanceAndNodeCode(instancePO.getWorkflowInstanceCode(), node.getWorkflowNodeCode());
        if (ObjectUtil.isEmpty(notifyRecordPOList)) {
            log.info("节点执行后置处理:instancePO={},node={},无抄送任务，跳过", instancePO, node);
            return;
        }
        List<String> notifyUserCodeList = notifyRecordPOList.stream().map(EmsWorkflowNotifyRecordPO::getNotifyUserCode).filter(approvalUserCode -> !CommonConstant.SYSTEM.equals(approvalUserCode)).collect(Collectors.toList());
        String notifyUserCodeStr = StrUtil.join(",", notifyUserCodeList);
        flowEngineMqProducer.sendOaEvent(instancePO.getWorkflowCode(), instancePO.getWorkflowInstanceCode(), node.getWorkflowNodeCode(), WorkflowSendOaEventTypeEnum.APPROVAL_NOTIFY, notifyUserCodeStr);
    }
}
