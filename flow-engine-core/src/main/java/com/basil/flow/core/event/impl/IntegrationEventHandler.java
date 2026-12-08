package com.basil.flow.core.event.impl;

import com.basil.flow.api.param.EventExecuteResult;
import com.basil.flow.api.param.FlowEventHandler;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

/**
 * 内置事件处理器 - 集成调用
 * <p>
 * 调用外部 API 接口。
 * 执行参数由 Executor 通过 paramSchema 模板 + EventContext 占位符替换生成，
 * 本处理器只需解析已替换好的 paramSchema 即可发起 HTTP 请求。
 *
 * @author luole
 */
@Slf4j
@Component
public class IntegrationEventHandler implements FlowEventHandler {

    private final RestTemplate restTemplate = new RestTemplate();

    @Override
    public String getEventCode() {
        return "builtin_integration";
    }

    @Override
    public String getEventName() {
        return "集成调用（内置）";
    }

    @Override
    public String getParamSchema() {
        return "{\n" +
                "    \"apiUrl\": \"https://api.example.com/workflow/${workflowInstanceCode}/notify\",\n" +
                "    \"method\": \"POST\",\n" +
                "    \"headers\": {\n" +
                "        \"Content-Type\": \"application/json\"\n" +
                "    },\n" +
                "    \"body\": {\n" +
                "        \"instanceCode\": \"${workflowInstanceCode}\",\n" +
                "        \"nodeCode\": \"${workflowNodeCode}\",\n" +
                "        \"submitter\": \"${submitUserCode}\",\n" +
                "        \"businessType\": \"${businessType}\",\n" +
                "        \"businessCode\": \"${businessCode}\"\n" +
                "    }\n" +
                "}";
    }

    @Override
    @SuppressWarnings("unchecked")
    public EventExecuteResult execute(Map<String, Object> params) {
        // Executor 已将 paramSchema 中的 ${xxx} 占位符替换为实际值
        String paramSchema = (String) params.get("paramSchema");
        if (paramSchema == null) {
            return EventExecuteResult.fail("集成调用缺少 paramSchema");
        }

        com.alibaba.fastjson.JSONObject schemaJson;
        try {
            schemaJson = com.alibaba.fastjson.JSON.parseObject(paramSchema);
        } catch (Exception e) {
            return EventExecuteResult.fail("集成调用 paramSchema 解析失败: " + e.getMessage());
        }

        String apiUrl = schemaJson.getString("apiUrl");
        String method = schemaJson.getString("method");

        if (apiUrl == null || method == null) {
            return EventExecuteResult.fail("集成调用缺少 apiUrl 或 method");
        }

        log.info("集成调用外部API: url={}, method={}", apiUrl, method);

        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            Map<String, Object> customHeaders = schemaJson.getObject("headers", Map.class);
            if (customHeaders != null) {
                customHeaders.forEach((k, v) -> headers.set(k, String.valueOf(v)));
            }

            Object body = schemaJson.get("body");
            HttpEntity<Object> entity = new HttpEntity<>(body, headers);

            HttpMethod httpMethod = HttpMethod.valueOf(method.toUpperCase());
            ResponseEntity<String> response = restTemplate.exchange(apiUrl, httpMethod, entity, String.class);

            log.info("集成调用完成: url={}, statusCode={}", apiUrl, response.getStatusCode());

            Map<String, Object> resultData = new HashMap<>();
            resultData.put("statusCode", response.getStatusCodeValue());
            resultData.put("body", response.getBody());
            return EventExecuteResult.success("集成调用成功", resultData);
        } catch (Exception e) {
            log.error("集成调用失败: url={}", apiUrl, e);
            return EventExecuteResult.fail("集成调用失败: " + e.getMessage());
        }
    }
}
