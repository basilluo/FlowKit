package com.basil.flow.core.event;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.spring.SpringUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.basil.flow.api.param.EventExecuteResult;
import com.basil.flow.api.param.FlowEventHandler;
import com.basil.flow.model.po.EventDefinitionPO;
import com.basil.flow.model.po.WorkflowNodeEventPO;
import com.basil.flow.service.EventDefinitionService;
import com.basil.flow.service.WorkflowNodeEventService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 流程事件触发与执行器
 * <p>
 * 职责：
 * 1. 节点调用 {@link #trigger} 传入触发时机和上下文
 * 2. 查询节点在该触发时机绑定的所有事件配置，按 execOrder 排序
 * 3. 根据事件类型找到对应处理器执行：
 * - 内置事件（NOTIFY/DATA/INTEGRATION）：从注册表获取固定处理器
 * - 自定义事件（CUSTOM）：通过 EventDefinitionPO.beanName 从 Spring 容器获取处理器实例
 * 4. 参数传递：
 * - 内置事件：直接从 EventContext 中获取所需信息，无需额外参数
 * - 集成调用：将 paramSchema 中的 ${xxx} 占位符替换为 EventContext 中的实际值，生成最终请求参数
 *
 * @author luole
 */
@Slf4j
@Component
public class EventHandlerExecutor {

    @Resource
    private WorkflowNodeEventService workflowNodeEventService;

    @Resource
    private EventDefinitionService eventDefinitionService;

    /**
     * 触发节点事件
     * <p>
     * 节点执行完成后调用此方法，传入触发时机和流程上下文。
     * 方法内部负责：查询事件配置 → 排序 → 逐个执行
     *
     * @param triggerPoint 触发时机（AFTER_LEAVE / BEFORE_ENTER）
     * @param context      流程上下文
     */
    public void trigger(String triggerPoint, EventContext context) {
        if (StrUtil.isBlank(triggerPoint) || context == null) {
            return;
        }

        // 1. 查询节点在该触发时机绑定的所有启用事件
        List<WorkflowNodeEventPO> bindings = workflowNodeEventService.list(
                new LambdaQueryWrapper<WorkflowNodeEventPO>()
                        .eq(WorkflowNodeEventPO::getWorkflowCode, context.getWorkflowCode())
                        .eq(WorkflowNodeEventPO::getNodeCode, context.getWorkflowNodeCode())
                        .eq(WorkflowNodeEventPO::getTriggerPoint, triggerPoint)
                        .eq(WorkflowNodeEventPO::getEnabled, true)
                        .orderByAsc(WorkflowNodeEventPO::getExecOrder)
        );

        if (ObjectUtil.isEmpty(bindings)) {
            return;
        }

        log.info("触发节点事件: nodeCode={}, triggerPoint={}, eventCount={}",
                context.getWorkflowNodeCode(), triggerPoint, bindings.size());

        // 2. 按 execOrder 逐个执行
        for (WorkflowNodeEventPO binding : bindings) {
            executeSingleEvent(binding, context);
        }
    }

    /**
     * 执行单个事件
     */
    private void executeSingleEvent(WorkflowNodeEventPO binding, EventContext context) {
        try {
            // 查询事件定义
            EventDefinitionPO eventDef = eventDefinitionService.getById(binding.getEventCode());
            if (eventDef == null) {
                log.warn("事件定义不存在: eventCode={}", binding.getEventCode());
                return;
            }

            // 解析处理器
            FlowEventHandler handler = resolveHandler(eventDef);
            if (handler == null) {
                log.warn("事件处理器不存在: eventCode={}, category={}", eventDef.getEventCode(), eventDef.getCategory());
                return;
            }

            // 构建执行参数（优先使用节点级别的 paramSchema，其次使用事件定义的 paramSchema）
            String effectiveParamSchema = StrUtil.isNotBlank(binding.getParamSchema())
                    ? binding.getParamSchema()
                    : eventDef.getParamSchema();
            Map<String, Object> params = buildParams(effectiveParamSchema, context);

            boolean isAsync = Boolean.TRUE.equals(eventDef.getDefaultAsync());
            log.info("执行节点事件: eventCode={}, eventName={}, category={}, async={}",
                    eventDef.getEventCode(), eventDef.getEventName(), eventDef.getCategory(), isAsync);

            if (isAsync) {
                executeAsync(handler, params);
                log.info("事件已提交异步执行: eventCode={}", eventDef.getEventCode());
            } else {
                EventExecuteResult result = executeSync(handler, params);
                if (!result.isSuccess()) {
                    log.warn("事件执行失败: eventCode={}, message={}", eventDef.getEventCode(), result.getMessage());
                }
            }
        } catch (Exception e) {
            log.error("执行节点事件异常: eventCode={}", binding.getEventCode(), e);
        }
    }

    /**
     * 解析事件处理器
     * <p>
     * 内置事件类型（NOTIFY/DATA/INTEGRATION）：从 EventHandlerRegistry 按 eventCode 获取
     * 自定义事件类型（CUSTOM）：通过 EventDefinitionPO.beanName 从 Spring 容器获取
     */
    private FlowEventHandler resolveHandler(EventDefinitionPO eventDef) {
        if ("CUSTOM".equals(eventDef.getCategory())) {
            // 自定义事件：通过 beanName 从 Spring 容器获取
            if (StrUtil.isBlank(eventDef.getBeanName())) {
                log.warn("自定义事件未配置 beanName: eventCode={}", eventDef.getEventCode());
                return null;
            }
            try {
                return SpringUtil.getBean(eventDef.getBeanName(), FlowEventHandler.class);
            } catch (Exception e) {
                log.error("获取自定义事件处理器失败: beanName={}", eventDef.getBeanName(), e);
                return null;
            }
        } else {
            // 内置事件：从注册表按 eventCode 获取（builtin_xxx）
            return EventHandlerRegistry.getHandler("builtin_" + eventDef.getCategory().toLowerCase());
        }
    }

    /**
     * 构建执行参数
     * <p>
     * 内置事件：不需要额外参数，处理器直接从 EventContext 取所需信息
     * 集成调用：paramSchema 中可能包含 ${xxx} 占位符，需替换为上下文实际值
     * 其他类型：传递空参数
     */
    private Map<String, Object> buildParams(String paramSchema, EventContext context) {
        Map<String, Object> params = new HashMap<>();
        params.put("context", context);

        if (StrUtil.isNotBlank(paramSchema)) {
            params.put("paramSchema", resolvePlaceholders(paramSchema, context));
        }

        return params;
    }

    /**
     * 将 paramSchema 中的 ${xxx} 占位符替换为 EventContext 中的实际值
     * <p>
     * 支持的占位符：
     * - ${workflowCode} → context.workflowCode
     * - ${workflowInstanceCode} → context.workflowInstanceCode
     * - ${workflowNodeCode} → context.workflowNodeCode
     * - ${submitUserCode} → context.submitUserCode
     * - ${businessCode} → context.businessCode
     * - ${businessType} → context.businessType
     * - ${businessSnapshot} → context.businessSnapshot
     */
    private String resolvePlaceholders(String template, EventContext context) {
        if (template == null) return null;
        return template
                .replace("${workflowCode}", StrUtil.nullToEmpty(context.getWorkflowCode()))
                .replace("${workflowInstanceCode}", StrUtil.nullToEmpty(context.getWorkflowInstanceCode()))
                .replace("${workflowNodeCode}", StrUtil.nullToEmpty(context.getWorkflowNodeCode()))
                .replace("${submitUserCode}", StrUtil.nullToEmpty(context.getSubmitUserCode()))
                .replace("${businessCode}", StrUtil.nullToEmpty(context.getBusinessCode()))
                .replace("${businessType}", StrUtil.nullToEmpty(context.getBusinessType()))
                .replace("${businessSnapshot}", StrUtil.nullToEmpty(context.getBusinessSnapshot()));
    }

    private EventExecuteResult executeSync(FlowEventHandler handler, Map<String, Object> params) {
        try {
            return handler.execute(params);
        } catch (Exception e) {
            log.error("事件同步执行异常", e);
            return EventExecuteResult.fail("事件执行异常: " + e.getMessage());
        }
    }

    @org.springframework.scheduling.annotation.Async("eventExecutor")
    public void executeAsync(FlowEventHandler handler, Map<String, Object> params) {
        try {
            handler.execute(params);
        } catch (Exception e) {
            log.error("事件异步执行异常", e);
        }
    }
}
