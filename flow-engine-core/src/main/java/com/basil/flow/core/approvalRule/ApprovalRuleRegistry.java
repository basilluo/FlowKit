package com.basil.flow.core.approvalRule;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import com.basil.flow.api.param.ApprovalRule;

/**
 * 审批规则注册表 — 所有 ApprovalRule 实现类自动注册
 * 三方项目只需实现 ApprovalRule 接口并加 @Component 即可接入
 */
@Slf4j
@Component
public class ApprovalRuleRegistry implements InitializingBean {

    @Resource
    private List<ApprovalRule> approvalRules;

    private static final Map<String, ApprovalRule> RULE_MAP = new ConcurrentHashMap<>();

    @Override
    public void afterPropertiesSet() {
        for (ApprovalRule rule : approvalRules) {
            String code = rule.getCode();
            if (RULE_MAP.containsKey(code)) {
                log.warn("审批规则 code 重复: {}，后注册的将覆盖前者", code);
            }
            RULE_MAP.put(code, rule);
            log.info("注册审批规则: code={}, class={}", code, rule.getClass().getSimpleName());
        }
    }

    public static ApprovalRule getRule(String code) {
        return RULE_MAP.get(code);
    }

    public static boolean containsCode(String code) {
        return RULE_MAP.containsKey(code);
    }
    /**
     * 获取所有已注册的审批规则（供前端下拉列表使用）
     */
    public static List<ApprovalRule> getAllRules() {
        return new ArrayList<>(RULE_MAP.values());
    }
}