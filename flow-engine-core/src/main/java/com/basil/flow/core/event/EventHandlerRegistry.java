package com.basil.flow.core.event;

import com.basil.flow.api.param.FlowEventHandler;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 流程事件处理器注册表 — 所有 FlowEventHandler 实现类自动注册
 * 第三方项目只需实现 FlowEventHandler 接口并加 @Component 即可接入
 *
 * @author luole
 */
@Slf4j
@Component
public class EventHandlerRegistry implements InitializingBean {

    @Resource
    private List<FlowEventHandler> eventHandlers;

    private static final Map<String, FlowEventHandler> HANDLER_MAP = new ConcurrentHashMap<>();

    @Override
    public void afterPropertiesSet() {
        for (FlowEventHandler handler : eventHandlers) {
            String code = handler.getEventCode();
            if (HANDLER_MAP.containsKey(code)) {
                log.warn("事件处理器 code 重复: {}，后注册的将覆盖前者", code);
            }
            HANDLER_MAP.put(code, handler);
            log.info("注册事件处理器: code={}, class={}", code, handler.getClass().getSimpleName());
        }
    }

    /**
     * 根据事件编码获取处理器
     */
    public static FlowEventHandler getHandler(String eventCode) {
        return HANDLER_MAP.get(eventCode);
    }

    /**
     * 是否包含指定事件编码的处理器
     */
    public static boolean containsHandler(String eventCode) {
        return HANDLER_MAP.containsKey(eventCode);
    }

    /**
     * 获取所有已注册的事件处理器（供前端下拉列表使用）
     */
    public static List<FlowEventHandler> getAllHandlers() {
        return new ArrayList<>(HANDLER_MAP.values());
    }
}
