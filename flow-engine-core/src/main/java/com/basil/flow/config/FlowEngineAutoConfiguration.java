package com.basil.flow.config;

import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

/**
 * FlowEngine 自动配置
 * <p>
 * 当其他项目依赖 flow-engine-core 时，自动扫描 com.basil.flow 下所有 Bean。
 * 被 META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports 注册。
 * </p>
 * <p>
 * 扫描的包包括：
 * - com.basil.flow.core: 核心引擎逻辑
 * - com.basil.flow.core.defaultimpl: 默认实现（当外部项目未提供实现时生效）
 * </p>
 *
 * @author FlowEngine
 */
@Configuration
@ComponentScan(basePackages = {"com.basil.flow.core", "com.basil.flow.config"})
public class FlowEngineAutoConfiguration {
}
