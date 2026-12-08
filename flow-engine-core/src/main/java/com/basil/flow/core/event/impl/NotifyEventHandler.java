package com.basil.flow.core.event.impl;

import com.basil.flow.api.param.EventExecuteResult;
import com.basil.flow.api.param.FlowEventHandler;
import com.basil.flow.core.event.EventContext;
import com.basil.flow.mq.producer.FlowEngineMqProducer;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.Map;

/**
 * 内置事件处理器 - 消息通知
 * <p>
 * 通过 MQ 发送消息通知（短信/邮件/微信等）
 * 参数从 EventContext 中获取，无需额外配置
 *
 * @author luole
 */
@Slf4j
@Component
public class NotifyEventHandler implements FlowEventHandler {

    @Resource
    private FlowEngineMqProducer flowEngineMqProducer;

    @Override
    public String getEventCode() {
        return "builtin_notify";
    }

    @Override
    public String getEventName() {
        return "消息通知（内置）";
    }

    @Override
    public String getParamSchema() {
        return "{\n" +
                "    \"notifyType\": \"EMAIL\",\n" +
                "    \"templateCode\": \"TPL_${businessType}\",\n" +
                "    \"receiver\": \"${submitUserCode}\"\n" +
                "}";
    }

    @Override
    public EventExecuteResult execute(Map<String, Object> params) {
        EventContext context = (EventContext) params.get("context");
        if (context == null) {
            return EventExecuteResult.fail("缺少事件上下文");
        }

        String paramSchema = (String) params.get("paramSchema");
        String notifyType = extractFromSchema(paramSchema, "notifyType");
        String receiver = extractFromSchema(paramSchema, "receiver");
        if (receiver == null) {
            receiver = context.getSubmitUserCode();
        }
        if (notifyType == null) {
            notifyType = "WECHAT";
        }

        log.info("发送消息通知: type={}, receiver={}, workflowInstanceCode={}", notifyType, receiver, context.getWorkflowInstanceCode());

        try {
            flowEngineMqProducer.sendMsgEvent(
                    context.getWorkflowCode(),
                    context.getWorkflowInstanceCode(),
                    context.getWorkflowNodeCode(),
                    com.basil.flow.common.enums.WorkflowSendEventTypeEnum.APPROVAL_NOTIFY,
                    com.alibaba.fastjson.JSON.toJSONString(params)
            );

            Map<String, Object> resultData = new HashMap<>();
            resultData.put("notifyType", notifyType);
            resultData.put("receiver", receiver);
            return EventExecuteResult.success("消息通知发送成功", resultData);
        } catch (Exception e) {
            log.error("消息通知发送失败", e);
            return EventExecuteResult.fail("消息通知发送失败: " + e.getMessage());
        }
    }

    /**
     * 从 paramSchema JSON 中提取指定字段的值
     */
    private String extractFromSchema(String schema, String field) {
        if (schema == null) return null;
        try {
            com.alibaba.fastjson.JSONObject json = com.alibaba.fastjson.JSON.parseObject(schema);
            if (json != null && json.containsKey(field)) {
                return json.getString(field);
            }
        } catch (Exception e) {
            // ignore
        }
        return null;
    }
}
