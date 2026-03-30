package com.yiheng.healthyassistant.config;

import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext;
import org.springframework.data.redis.serializer.StringRedisSerializer;
import org.springframework.context.annotation.Bean;

import java.time.Duration;

/**
 * Redis 配置
 *
 * 配置Redis的序列化器：
 * - Key使用字符串序列化器，便于在Redis CLI中查看
 * - Value使用JSON序列化器，支持复杂对象的序列化和反序列化
 * - Hash的Key和Value同样采用相应的序列化器
 *
 * @author 梁毅恒
 */
@EnableCaching
@Configuration
public class RedisConfig {

    /**
     * 配置RedisTemplate
     *
     * 优点：
     * 1. Key以字符串形式存储，易于在Redis客户端中调试
     * 2. Value以JSON形式存储，支持序列化和反序列化任意类型的Java对象
     * 3. 适合Spring项目中使用，与RedisRepository兼容
     *
     * @param connectionFactory Redis连接工厂
     * @return 配置后的RedisTemplate
     */
    @Bean
    public RedisTemplate<String, Object> redisTemplate(RedisConnectionFactory connectionFactory) {
        RedisTemplate<String, Object> template = new RedisTemplate<>();
        template.setConnectionFactory(connectionFactory);

        // 配置Key的序列化器
        StringRedisSerializer stringRedisSerializer = new StringRedisSerializer();
        // 普通Key使用字符串序列化
        template.setKeySerializer(stringRedisSerializer);
        // Hash的Key也使用字符串序列化
        template.setHashKeySerializer(stringRedisSerializer);

        // 配置Value的序列化器
        GenericJackson2JsonRedisSerializer jsonRedisSerializer = new GenericJackson2JsonRedisSerializer();
        // 普通Value使用JSON序列化，支持任意对象
        template.setValueSerializer(jsonRedisSerializer);
        // Hash的Value也使用JSON序列化
        template.setHashValueSerializer(jsonRedisSerializer);

        // 初始化RedisTemplate
        template.afterPropertiesSet();
        return template;
    }

    /**
     * StringRedisTemplate — 供 AiRateLimitService 等使用纯字符串操作
     */
    @Bean
    public StringRedisTemplate stringRedisTemplate(RedisConnectionFactory connectionFactory) {
        return new StringRedisTemplate(connectionFactory);
    }

    /**
     * RedisCacheManager — 支持 @Cacheable / @CacheEvict 注解缓存
     *
     * 统一配置：
     * - Key 用字符串序列化，Redis CLI 中可读
     * - Value 用 JSON 序列化，支持任意对象
     * - 默认 TTL 5 分钟，防止缓存永久占用内存
     */
    @Bean
    public RedisCacheManager cacheManager(RedisConnectionFactory connectionFactory) {
        RedisCacheConfiguration config = RedisCacheConfiguration.defaultCacheConfig()
                .entryTtl(Duration.ofMinutes(5))
                .serializeKeysWith(RedisSerializationContext.SerializationPair
                        .fromSerializer(new StringRedisSerializer()))
                .serializeValuesWith(RedisSerializationContext.SerializationPair
                        .fromSerializer(new GenericJackson2JsonRedisSerializer()))
                .disableCachingNullValues();  // null 值不缓存，避免缓存穿透

        return RedisCacheManager.builder(connectionFactory)
                .cacheDefaults(config)
                .build();
    }
}