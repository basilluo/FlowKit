package com.basil.flow.ui;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Configuration;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Flow UI 自动配置类
 * <p>
 * 当其他项目引入 flow-ui 依赖时，自动配置静态资源映射，
 * 使得可以通过 /flow-ui/ 路径访问前端页面。
 * </p>
 *
 * @author FlowEngine
 */
@Configuration
public class FlowUiAutoConfiguration implements WebMvcConfigurer {

    private static final Logger log = LoggerFactory.getLogger(FlowUiAutoConfiguration.class);

    public FlowUiAutoConfiguration() {
        log.info("========================================");
        log.info("Flow UI 自动配置类已加载");
        log.info("========================================");
    }

    /**
     * 配置静态资源映射
     * <p>
     * 将 /flow-ui/** 的请求映射到 classpath:/static/ 目录，
     * 这样 JAR 包中的前端资源就能被正确访问。
     * </p>
     */
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        log.info("配置 Flow UI 静态资源映射: /flow-ui/** -> classpath:/static/");
        // 映射 /flow-ui/ 路径到静态资源
        registry.addResourceHandler("/flow-ui/**")
                .addResourceLocations("classpath:/static/")
                .setCachePeriod(86400); // 缓存 1 天
    }

    /**
     * 根路径控制器
     * 将 /flow-ui/ 重定向到 /flow-ui/index.html
     */
    @Controller
    public static class FlowUiRootController {

        @GetMapping("/flow-ui/")
        public String redirectToIndex() {
            return "forward:/flow-ui/index.html";
        }

        @GetMapping("/flow-ui")
        public String redirectToIndexNoSlash() {
            return "forward:/flow-ui/index.html";
        }
    }
}
