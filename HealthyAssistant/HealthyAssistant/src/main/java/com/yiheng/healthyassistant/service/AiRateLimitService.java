package com.yiheng.healthyassistant.service;

import com.yiheng.healthyassistant.service.ISysConfigService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * AI 每日调用次数限流服务（基于 Redis）
 *
 * Redis Key 格式：ai_limit:{userId}:{yyyy-MM-dd}
 * 值：当天已调用次数（字符串整数）
 * TTL：到当天 23:59:59 自动过期，无需手动清除
 *
 * 限制上限从 sys_config 表读取 key=ai_daily_limit，
 * 读取失败或未配置时使用默认值 50。
 *
 * @author 梁毅恒
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AiRateLimitService {

    private final StringRedisTemplate redisTemplate;
    private final ISysConfigService   sysConfigService;

    /** Redis key 前缀 */
    private static final String KEY_PREFIX    = "ai_limit:";
    /** sys_config 中的配置键名 */
    private static final String CONFIG_KEY    = "ai_daily_limit";
    /** 配置读取失败时的兜底默认值 */
    private static final int    DEFAULT_LIMIT = 50;

    // ── 对外接口 ──────────────────────────────────────────────────────────────

    /**
     * 尝试消耗一次调用配额。
     *
     * @param userId 当前用户 ID
     * @return true = 允许调用；false = 已超出今日上限
     */
    public boolean tryAcquire(Long userId) {
        String key   = buildKey(userId);
        int    limit = getDailyLimit();

        // INCR 是原子操作，并发安全
        Long current = redisTemplate.opsForValue().increment(key);
        if (current == null) {
            // Redis 异常时降级放行，不影响用户体验
            log.warn("[RateLimit] Redis INCR 返回 null，降级放行 userId={}", userId);
            return true;
        }

        // 首次写入时设置 TTL（到今天 23:59:59 剩余秒数）
        if (current == 1) {
            long ttlSeconds = secondsUntilEndOfDay();
            redisTemplate.expire(key, Duration.ofSeconds(ttlSeconds));
            log.debug("[RateLimit] 首次调用，设置 TTL={}s key={}", ttlSeconds, key);
        }

        if (current > limit) {
            log.info("[RateLimit] userId={} 今日已达上限 {}/{}", userId, current - 1, limit);
            // 超限后把计数回退，避免数字一直涨（不影响逻辑，但更准确）
            redisTemplate.opsForValue().decrement(key);
            return false;
        }

        log.debug("[RateLimit] userId={} 今日已用 {}/{}", userId, current, limit);
        return true;
    }

    /**
     * 查询当前用户今日剩余次数（用于前端展示）。
     *
     * @return RemainingVo { used, limit, remaining }
     */
    public RemainingVo getRemaining(Long userId) {
        String key   = buildKey(userId);
        int    limit = getDailyLimit();
        String val   = redisTemplate.opsForValue().get(key);
        int    used  = (val == null) ? 0 : Integer.parseInt(val);
        return new RemainingVo(used, limit, Math.max(0, limit - used));
    }

    // ── 内部工具 ──────────────────────────────────────────────────────────────

    /** 构造 Redis key：ai_limit:{userId}:{今日日期} */
    private String buildKey(Long userId) {
        return KEY_PREFIX + userId + ":" + LocalDate.now();
    }

    /**
     * 从 sys_config 读取每日上限（经 Redis 缓存，5分钟TTL），失败时返回默认值 50
     * 管理员在后台修改后 @CacheEvict 自动清缓存，下次调用立即生效
     */
    private int getDailyLimit() {
        try {
            String val = sysConfigService.getConfigValue(CONFIG_KEY);
            if (val != null) {
                return Math.max(1, Integer.parseInt(val.trim()));
            }
        } catch (Exception e) {
            log.warn("[RateLimit] 读取 {} 失败，使用默认值 {}: {}", CONFIG_KEY, DEFAULT_LIMIT, e.getMessage());
        }
        return DEFAULT_LIMIT;
    }

    /** 计算到今天 23:59:59 还剩多少秒 */
    private long secondsUntilEndOfDay() {
        LocalDateTime endOfDay = LocalDate.now().atTime(LocalTime.MAX);
        return java.time.temporal.ChronoUnit.SECONDS.between(LocalDateTime.now(), endOfDay);
    }

    /**
     * 退还一次配额（AI 调用失败时调用，不扣用户次数）
     */
    public void refund(Long userId) {
        String key = buildKey(userId);
        String val = redisTemplate.opsForValue().get(key);
        if (val != null && Integer.parseInt(val) > 0) {
            redisTemplate.opsForValue().decrement(key);
            log.info("[RateLimit] AI调用失败，退还次数 userId={}", userId);
        }
    }

    // ── 返回值 VO（内部使用）────────────────────────────────────────────────

    public record RemainingVo(int used, int limit, int remaining) {}
}