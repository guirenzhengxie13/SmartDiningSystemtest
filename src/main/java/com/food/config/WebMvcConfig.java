package com.food.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebMvcConfig implements WebMvcConfigurer {
    private static final Logger logger = LoggerFactory.getLogger(WebMvcConfig.class);
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // 配置静态资源映射
        // 1. 映射JAR包中的静态图片（适用于初始示例图片）
        // 2. 映射Docker卷挂载的上传图片（适用于后台管理上传的图片）
        registry.addResourceHandler("/images/**")
                .addResourceLocations("classpath:/static/images/")  // JAR包中的静态图片
                .addResourceLocations("file:/app/images/")         // Docker卷中的上传图片
                .setCachePeriod(3600) // 设置缓存时间，提高性能
                .resourceChain(true); // 启用资源链，提高性能
        
        // 添加日志输出，验证配置是否生效
        logger.info("WebMvcConfig配置已加载：/images/** 映射到 classpath:/static/images/ 和 file:/app/images/");
    }
}