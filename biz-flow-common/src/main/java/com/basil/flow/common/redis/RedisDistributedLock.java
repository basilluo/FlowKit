package com.basil.flow.common.redis;

import java.lang.annotation.*;

@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface RedisDistributedLock {
    String key();
    String keepSeconds() default "5";
    String errorMsg() default "操作过于频繁，请稍后重试";
}
