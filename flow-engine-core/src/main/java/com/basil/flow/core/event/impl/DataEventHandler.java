package com.basil.flow.core.event.impl;

import com.basil.flow.api.param.EventExecuteResult;
import com.basil.flow.api.param.FlowEventHandler;
import com.basil.flow.core.event.EventContext;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * 内置事件处理器 - 数据同步
 * 数据变更/同步类事件，从 EventContext 获取流程信息
 *
 * @author luole
 */
@Slf4j
@Component
public class DataEventHandler implements FlowEventHandler {

    @Override
    public String getEventCode() {
        return "builtin_data";
    }

    @Override
    public String getEventName() {
        return "数据同步（内置）";
    }

    @Override
    public String getParamSchema() {
        return "{\n" +
                "    \"dataSource\": \"flow_engine\",\n" +
                "    \"syncType\": \"UPDATE\",\n" +
                "    \"businessType\": \"${businessType}\",\n" +
                "    \"businessCode\": \"${businessCode}\"\n" +
                "}";
    }

    @Override
    public EventExecuteResult execute(Map<String, Object> params) {
        EventContext context = (EventContext) params.get("context");
        if (context == null) {
            return EventExecuteResult.fail("缺少事件上下文");
        }

        log.info("数据同步事件: businessType={}, businessCode={}, workflowInstanceCode={}",
                context.getBusinessType(), context.getBusinessCode(), context.getWorkflowInstanceCode());

        Map<String, Object> resultData = new HashMap<>();
        resultData.put("businessType", context.getBusinessType());
        resultData.put("businessCode", context.getBusinessCode());
        return EventExecuteResult.success("数据同步执行成功", resultData);
    }
}
