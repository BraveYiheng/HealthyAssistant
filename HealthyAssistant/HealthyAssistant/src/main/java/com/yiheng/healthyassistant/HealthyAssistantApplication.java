package com.yiheng.healthyassistant;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.scheduling.annotation.EnableAsync;

/**
 * 个性化健康生活助手系统 - 主启动类
 *
 * @author 梁毅恒
 * @date 2026-03-05
 */
@SpringBootApplication
@EnableAsync   // 启用Spring异步方法支持，允许在服务层使用@Async注解实现异步执行
@EnableCaching // 启用Spring Cache缓存支持
@MapperScan("com.yiheng.healthyassistant.mapper")
public class HealthyAssistantApplication {

	public static void main(String[] args) {
		SpringApplication.run(HealthyAssistantApplication.class, args);
	}

}
