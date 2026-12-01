package com.basil.flow.common.redis;

import com.basil.flow.common.base.exception.AppException;
import com.basil.flow.common.base.model.SystemState;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.core.DefaultParameterNameDiscoverer;
import org.springframework.core.ParameterNameDiscoverer;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.expression.EvaluationContext;
import org.springframework.expression.ExpressionParser;
import org.springframework.expression.spel.standard.SpelExpressionParser;
import org.springframework.expression.spel.support.StandardEvaluationContext;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.lang.reflect.Method;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Aspect
@Component
@Slf4j
public class RedisDistributedLockAspect {

    private static final String LOCK_KEY_PREFIX = "flowkit:lock:";
    private static final Pattern SPEL_PATTERN = Pattern.compile("#\\{([^}]+)}");

    @Resource
    private StringRedisTemplate stringRedisTemplate;

    @Around("@annotation(redisDistributedLock)")
    public Object around(ProceedingJoinPoint joinPoint, RedisDistributedLock redisDistributedLock) throws Throwable {
        String lockKey = resolveLockKey(joinPoint, redisDistributedLock.key());
        int keepSeconds = Integer.parseInt(redisDistributedLock.keepSeconds());

        Boolean acquired = stringRedisTemplate.opsForValue()
                .setIfAbsent(LOCK_KEY_PREFIX + lockKey, "1", keepSeconds, TimeUnit.SECONDS);

        if (!Boolean.TRUE.equals(acquired)) {
            throw new AppException(new LockErrorState(redisDistributedLock.errorMsg()));
        }

        try {
            return joinPoint.proceed();
        } finally {
            stringRedisTemplate.delete(LOCK_KEY_PREFIX + lockKey);
        }
    }

    private String resolveLockKey(ProceedingJoinPoint joinPoint, String keyExpression) {
        Matcher matcher = SPEL_PATTERN.matcher(keyExpression);
        if (!matcher.find()) {
            return keyExpression;
        }

        ExpressionParser parser = new SpelExpressionParser();
        ParameterNameDiscoverer discoverer = new DefaultParameterNameDiscoverer();
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        String[] paramNames = discoverer.getParameterNames(method);
        Object[] args = joinPoint.getArgs();

        EvaluationContext context = new StandardEvaluationContext();
        if (paramNames != null) {
            for (int i = 0; i < paramNames.length; i++) {
                ((StandardEvaluationContext) context).setVariable(paramNames[i], args[i]);
            }
        }

        StringBuffer result = new StringBuffer();
        matcher.reset();
        while (matcher.find()) {
            String spel = matcher.group(1);
            // 自动添加 # 前缀以访问 context 中的变量（注解中使用 #{user.userCode} 即可）
            String variableSpel = spel.startsWith("#") ? spel : "#" + spel;
            Object value;
            try {
                value = parser.parseExpression(variableSpel).getValue(context);
            } catch (Exception e) {
                log.warn("解析 SpEL 表达式 [{}] 失败, 参数可能为 null: {}", spel, e.getMessage());
                value = null;
            }
            matcher.appendReplacement(result, value != null ? value.toString() : "");
        }
        matcher.appendTail(result);
        return result.toString();
    }

    private static class LockErrorState implements SystemState {
        private final String message;

        LockErrorState(String message) {
            this.message = message;
        }

        @Override
        public Integer getCode() {
            return 429;
        }

        @Override
        public String getMessage() {
            return message;
        }
    }
}
