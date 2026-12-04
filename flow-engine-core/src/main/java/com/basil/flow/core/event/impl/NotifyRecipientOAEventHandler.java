package com.basil.flow.core.event.impl;

import cn.hutool.core.util.ObjectUtil;
import com.basil.flow.api.param.EventExecuteResult;
import com.basil.flow.api.param.FlowEventHandler;
import com.basil.flow.common.constants.CommonConstant;
import com.basil.flow.common.enums.WorkflowSendEventTypeEnum;
import com.basil.flow.model.po.WorkflowInstanceNodeRecipientPO;
import com.basil.flow.mq.producer.FlowEngineMqProducer;
import com.basil.flow.service.WorkflowInstanceNodeRecipientService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 内置事件处理器 - 消息通知
 * 通过 MQ 发送消息通知（短信/邮件/微信等）
 * <p>
 * paramSchema:
 * {
 * "type": "object",
 * "properties": {
 * "notifyType": {
 * "type": "string",
 * "enum": ["SMS", "EMAIL", "WECHAT"],
 * "description": "通知类型"
 * },
 * "templateCode": {
 * "type": "string",
 * "description": "模板编码"
 * },
 * "receiver": {
 * "type": "string",
 * "description": "接收人编码"
 * },
 * "params": {
 * "type": "object",
 * "description": "模板参数"
 * }
 * },
 * "required": ["notifyType", "receiver"]
 * }
 *
 * @author luole
 */
@Slf4j
@Component
public class NotifyRecipientOAEventHandler implements FlowEventHandler {

    @Resource
    private FlowEngineMqProducer flowEngineMqProducer;
    @Resource
    private WorkflowInstanceNodeRecipientService nodeRecipientService;

    @Override
    public String getEventCode() {
        return "oa_notify";
    }

    @Override
    public String getEventName() {
        return "消息通知（OA）";
    }

    @Override
    public String getParamSchema() {
        return "{\n" +
                "    \"type\": \"object\",\n" +
                "    \"properties\": {\n" +
                "        \"notifyType\": {\n" +
                "            \"type\": \"string\",\n" +
                "            \"enum\": [\"SMS\", \"EMAIL\", \"OA\"],\n" +
                "            \"description\": \"通知类型\"\n" +
                "        },\n" +
                "        \"templateCode\": {\n" +
                "            \"type\": \"string\",\n" +
                "            \"description\": \"模板编码\"\n" +
                "        },\n" +
                "        \"receiver\": {\n" +
                "            \"type\": \"string\",\n" +
                "            \"description\": \"接收人编码\"\n" +
                "        },\n" +
                "        \"params\": {\n" +
                "            \"type\": \"object\",\n" +
                "            \"description\": \"模板参数\"\n" +
                "        }\n" +
                "    },\n" +
                "    \"required\": [\"notifyType\", \"receiver\"]\n" +
                "}";
    }

    @Override
    public EventExecuteResult execute(Map<String, Object> params) {
        String workflowCode = (String) params.get("workflowCode");
        String workflowInstanceCode = (String) params.get("workflowInstanceCode");
        String workflowNodeCode = (String) params.get("workflowNodeCode");

        if (workflowNodeCode == null || workflowInstanceCode == null) {
            return EventExecuteResult.fail("缺少必填参数: workflowNodeCode, workflowInstanceCode");
        }

        log.info("发送消息通知: workflowCode={}, workflowInstanceCode={}, workflowNodeCode={}", workflowCode, workflowInstanceCode, workflowNodeCode);

        try {
            // TODO: 根据 notifyType 调用不同的通知渠道
            // SMS -> 短信服务
            // EMAIL -> 邮件服务
            // WECHAT -> 微信通知
            //生成节点推送oa待办任务
            //查询出该节点待办任务
            List<WorkflowInstanceNodeRecipientPO> recipientPOList = nodeRecipientService.getByInstanceAndNodeCode(workflowInstanceCode, workflowNodeCode);
            if (ObjectUtil.isEmpty(recipientPOList)) {
                return EventExecuteResult.fail("消息通知发送失败: " + "没有找到待办任务");
            }
            List<String> userCodeList = recipientPOList.stream().map(WorkflowInstanceNodeRecipientPO::getApprovalUserCode).filter(approvalUserCode -> !CommonConstant.SYSTEM.equals(approvalUserCode)).collect(Collectors.toList());
            String userCodeStr = String.join(",", userCodeList);
            log.info("发送消息通知: userCodeStr={}", userCodeStr);
            flowEngineMqProducer.sendMsgEvent(workflowCode, workflowInstanceCode, workflowNodeCode, WorkflowSendEventTypeEnum.APPROVAL_TODO, userCodeStr);

            Map<String, Object> resultData = new HashMap<>();
            resultData.put("notifyType", "OA");
            resultData.put("receiver", userCodeList);
            return EventExecuteResult.success("消息通知发送成功", resultData);
        } catch (Exception e) {
            log.error("消息通知发送失败", e);
            return EventExecuteResult.fail("消息通知发送失败: " + e.getMessage());
        }
    }
}
