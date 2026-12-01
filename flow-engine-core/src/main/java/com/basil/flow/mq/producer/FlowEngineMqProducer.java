package com.basil.flow.mq.producer;

import com.basil.flow.common.enums.WorkflowSendOaEventTypeEnum;
import com.basil.flow.common.enums.WorkflowStatusEnum;
import com.basil.flow.service.workflow.EmsWorkflowInstanceService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

@Component
@Slf4j
public class FlowEngineMqProducer {

    @Resource
    private EmsWorkflowInstanceService instanceService;

    public void sendWorkflowFinishedMq(String workflowInstanceCode, WorkflowStatusEnum statusEnum) {
        log.info("[MQ已禁用] sendWorkflowFinishedMq: workflowInstanceCode={}, status={}", workflowInstanceCode, statusEnum);
    }

    public void sendOaEvent(String workflowCode, String workflowInstanceCode, String workflowNodeCode,
                            WorkflowSendOaEventTypeEnum typeEnum, String eventParam) {
        log.info("[MQ已禁用] sendOaEvent: workflowInstanceCode={}, nodeCode={}, type={}", workflowInstanceCode, workflowNodeCode, typeEnum);
    }

    public void sendNoWorkflowFinishedMq(String businessCode, String businessType) {
        log.info("[MQ已禁用] sendNoWorkflowFinishedMq: businessCode={}, businessType={}", businessCode, businessType);
    }
}
