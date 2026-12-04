package com.basil.flow.core.event.impl;

import com.basil.flow.api.param.EventExecuteResult;
import com.basil.flow.api.param.FlowEventHandler;
import com.basil.flow.core.event.EventContext;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * 示例事件处理器 - 测试事件
 * 演示如何实现 FlowEventHandler 接口
 *
 * @author luole
 */
@Slf4j
@Component
public class TestEventHandler implements FlowEventHandler {

    @Override
    public String getEventCode() {
        return "test_event";
    }

    @Override
    public String getEventName() {
        return "测试事件";
    }

    @Override
    public String getParamSchema() {
        return "{\n" +
                "    \"message\": \"测试消息: instance=${workflowInstanceCode}, node=${workflowNodeCode}\"\n" +
                "}";
    }

    @Override
    public EventExecuteResult execute(Map<String, Object> params) {
        EventContext context = (EventContext) params.get("context");
        log.info("执行测试事件, workflowInstanceCode={}", context != null ? context.getWorkflowInstanceCode() : "null");
        Map<String, Object> resultData = new HashMap<>();
        resultData.put("message", "测试事件执行成功");
        return EventExecuteResult.success("测试事件执行成功", resultData);
    }
}
