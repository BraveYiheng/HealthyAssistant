package com.yiheng.healthyassistant.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Web MVC 配置
 *
 * 配置内容：
 * 1. CORS 跨域资源共享配置：允许前端Vue项目访问后端API
 * 2. 配置允许的请求方法、请求头和是否发送凭证
 *
 * @author 梁毅恒
 */
@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    /**
     * 添加跨域映射配置
     *
     * 说明：前端Vue应用运行在5173端口，需要跨域访问后端API，
     * 因此需要配置CORS允许该来源的请求
     *
     * @param registry CorsRegistry 跨域注册表
     */
    //Security级别优先，可以删除
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
                // 允许来自Vue前端的请求（开发环境地址）
                .allowedOrigins("http://localhost:5173")
                // 允许的HTTP方法
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                // 允许的请求头
                .allowedHeaders("*")
                // 是否允许发送凭证（cookies、authorization header等）
                .allowCredentials(true)
                // 预检请求的缓存时间（秒），减少跨域请求次数
                .maxAge(3600);
    }
}

