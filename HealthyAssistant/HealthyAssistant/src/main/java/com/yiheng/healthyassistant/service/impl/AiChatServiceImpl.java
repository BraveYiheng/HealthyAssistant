package com.yiheng.healthyassistant.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yiheng.healthyassistant.entity.*;
import com.yiheng.healthyassistant.mapper.AiChatMapper;
import com.yiheng.healthyassistant.service.*;
import com.yiheng.healthyassistant.service.AiRateLimitService;
import com.yiheng.healthyassistant.service.IHabitLogService;
import com.yiheng.healthyassistant.vo.chat.ChatMessageVo;
import com.yiheng.healthyassistant.vo.chat.ChatSessionVo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * AI 智能问答服务实现
 * - 多轮对话（完整历史上下文传给 AI）
 * - System Prompt 整合：健康档案 + 近7天饮食/运动/睡眠 + 习惯打卡
 * - 会话管理：新建 / 列表 / 删除
 *
 * @author 梁毅恒
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AiChatServiceImpl extends ServiceImpl<AiChatMapper, AiChat>
        implements IAiChatService {

    private final IHealthProfileService  healthProfileService;
    private final IDietRecordService     dietRecordService;
    private final IExerciseRecordService exerciseRecordService;
    private final ISleepRecordService    sleepRecordService;
    private final IHabitService          habitService;
    private final IHabitLogService       habitLogService;
    private final AiRateLimitService     rateLimitService;

    @Value("${zhipu.api-key:}")
    private String zhipuApiKey;

    private static final String ZHIPU_API_URL = "https://open.bigmodel.cn/api/paas/v4/chat/completions";
    private static final String ZHIPU_MODEL   = "glm-4-flash";
    private final RestTemplate  restTemplate  = new RestTemplate();

    private static final DateTimeFormatter FMT_DT   = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private static final DateTimeFormatter FMT_HM   = DateTimeFormatter.ofPattern("HH:mm");
    private static final DateTimeFormatter FMT_MMDD = DateTimeFormatter.ofPattern("MM-dd HH:mm");

    // =========================================================================
    // 会话管理
    // =========================================================================

    @Override
    public List<ChatSessionVo> getUserSessions(Long userId) {
        List<AiChat> msgs = this.list(new LambdaQueryWrapper<AiChat>()
                .eq(AiChat::getUserId, userId)
                .in(AiChat::getRole, List.of("user", "assistant"))
                .orderByAsc(AiChat::getCreatedAt));

        Map<Long, List<AiChat>> bySession = msgs.stream()
                .collect(Collectors.groupingBy(
                        AiChat::getSessionId, LinkedHashMap::new, Collectors.toList()));

        List<ChatSessionVo> result = new ArrayList<>();
        for (Map.Entry<Long, List<AiChat>> entry : bySession.entrySet()) {
            List<AiChat> list = entry.getValue();

            // 标题：第一条 user 消息前15字
            String title = list.stream()
                    .filter(m -> "user".equals(m.getRole()))
                    .findFirst()
                    .map(m -> {
                        String t = m.getContent().trim().replace("\n", " ");
                        return t.length() > 15 ? t.substring(0, 15) + "…" : t;
                    })
                    .orElse("新对话");

            String latestTime = list.stream()
                    .map(AiChat::getCreatedAt).filter(Objects::nonNull)
                    .max(LocalDateTime::compareTo)
                    .map(t -> t.format(FMT_DT)).orElse("");

            ChatSessionVo vo = new ChatSessionVo();
            vo.setSessionId(entry.getKey());
            vo.setTitle(title);
            vo.setLatestTime(latestTime);
            vo.setMessageCount(list.size());
            result.add(vo);
        }

        result.sort(Comparator.comparing(ChatSessionVo::getLatestTime,
                Comparator.nullsLast(Comparator.reverseOrder())));
        return result;
    }

    @Override
    public Long createNewSession(Long userId) {
        Long sessionId = System.currentTimeMillis();
        AiChat system = AiChat.builder()
                .userId(userId).sessionId(sessionId)
                .role("system").content(buildSystemPrompt(userId))
                .createdAt(LocalDateTime.now())
                .build();
        this.save(system);
        log.info("[Chat] 新建会话 userId={} sessionId={}", userId, sessionId);
        return sessionId;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteSession(Long userId, Long sessionId) {
        long owned = this.count(new LambdaQueryWrapper<AiChat>()
                .eq(AiChat::getUserId,    userId)
                .eq(AiChat::getSessionId, sessionId));
        if (owned == 0) throw new RuntimeException("无权限删除该会话");

        this.remove(new LambdaQueryWrapper<AiChat>()
                .eq(AiChat::getUserId,    userId)
                .eq(AiChat::getSessionId, sessionId));
        log.info("[Chat] 删除会话 userId={} sessionId={}", userId, sessionId);
    }

    @Override
    public List<ChatMessageVo> getSessionHistory(Long userId, Long sessionId) {
        boolean owned = this.count(new LambdaQueryWrapper<AiChat>()
                .eq(AiChat::getUserId,    userId)
                .eq(AiChat::getSessionId, sessionId)) > 0;
        if (!owned) throw new RuntimeException("无权限访问该会话");

        return this.list(new LambdaQueryWrapper<AiChat>()
                        .eq(AiChat::getUserId,    userId)
                        .eq(AiChat::getSessionId, sessionId)
                        .ne(AiChat::getRole,      "system")
                        .orderByAsc(AiChat::getCreatedAt))
                .stream().map(this::toMsgVo).collect(Collectors.toList());
    }

    @Override
    public ChatMessageVo sendAndReply(Long userId, Long sessionId, String content) {
        // ★ 限流检查：超出今日配额直接拒绝
        if (!rateLimitService.tryAcquire(userId)) {
            throw new com.yiheng.healthyassistant.exception.BusinessException(
                    429, "今日 AI 对话次数已达上限，明天再来吧 🌙");
        }

        // 1. 保存用户消息
        AiChat userMsg = AiChat.builder()
                .userId(userId).sessionId(sessionId)
                .role("user").content(content)
                .createdAt(LocalDateTime.now())
                .build();
        this.save(userMsg);

        // 2. 取本会话全部消息（含 system）组装多轮上下文
        List<AiChat> history = this.list(new LambdaQueryWrapper<AiChat>()
                .eq(AiChat::getUserId,    userId)
                .eq(AiChat::getSessionId, sessionId)
                .orderByAsc(AiChat::getCreatedAt));

        List<Map<String, String>> messages = history.stream()
                .map(h -> Map.of("role", h.getRole(), "content", h.getContent()))
                .collect(Collectors.toList());

        // 3. 调用智谱 AI
        String reply = callZhipuAi(messages, userId);

        // ★ AI 调用失败（降级文案标记）时退还次数，不扣用户配额
        boolean aiFailed = reply.contains("暂时无法响应") || reply.contains("暂未配置");
        if (aiFailed) {
            rateLimitService.refund(userId);
            log.warn("[Chat] AI调用失败，已退还次数 userId={}", userId);
        }

        // 4. 保存 AI 回复
        AiChat assistantMsg = AiChat.builder()
                .userId(userId).sessionId(sessionId)
                .role("assistant").content(reply)
                .createdAt(LocalDateTime.now())
                .build();
        this.save(assistantMsg);

        return toMsgVo(assistantMsg);
    }

    @Override
    public void refreshSystemPrompt(Long userId, Long sessionId) {
        this.remove(new LambdaQueryWrapper<AiChat>()
                .eq(AiChat::getUserId,    userId)
                .eq(AiChat::getSessionId, sessionId)
                .eq(AiChat::getRole,      "system"));
        AiChat system = AiChat.builder()
                .userId(userId).sessionId(sessionId)
                .role("system").content(buildSystemPrompt(userId))
                .createdAt(LocalDateTime.now())
                .build();
        this.save(system);
        log.info("[Chat] 刷新 system prompt userId={} sessionId={}", userId, sessionId);
    }

    // =========================================================================
    // System Prompt：整合用户全量健康数据
    // =========================================================================

    private String buildSystemPrompt(Long userId) {
        StringBuilder sb = new StringBuilder();
        sb.append("你是专业健康助手 HealthAI。")
                .append("以下是该用户的真实健康数据，请严格基于这些数据回答，")
                .append("给出个性化具体建议，不要泛泛而谈。\n\n");

        LocalDate today = LocalDate.now();

        // ── 健康档案 + 体重趋势 ───────────────────────────────────────────────
        try {
            HealthProfile p = healthProfileService.getUserProfile(userId);
            if (p != null) {
                List<WeightLog> wl = healthProfileService.getWeightTrend(userId, 1);
                String weight = wl.isEmpty() ? "未记录"
                        : wl.get(0).getWeight().toPlainString() + "kg";
                String bmi = (wl.isEmpty() || wl.get(0).getBmi() == null)
                        ? "未知" : wl.get(0).getBmi().toPlainString();
                String height   = p.getHeight() != null ? p.getHeight().toPlainString() : "未记录";
                String targetW  = p.getTargetWeight() != null
                        ? p.getTargetWeight().toPlainString() + "kg" : "未设置";
                String goalText = switch (p.getHealthGoal() == null ? "" : p.getHealthGoal()) {
                    case "lose_weight"     -> "减重";
                    case "maintain"        -> "维持体重";
                    case "gain_muscle"     -> "增肌";
                    case "improve_fitness" -> "提升体能";
                    default -> p.getHealthGoal() != null ? p.getHealthGoal() : "未设置";
                };
                String actText = switch (p.getActivityLevel() == null ? "" : p.getActivityLevel()) {
                    case "sedentary" -> "久坐";
                    case "light"     -> "轻度活动";
                    case "moderate"  -> "中度活动";
                    case "active"    -> "高度活动";
                    default -> p.getActivityLevel() != null ? p.getActivityLevel() : "未知";
                };
                sb.append("【个人指标】\n")
                        .append(String.format("身高：%scm | 体重：%s | BMI：%s\n", height, weight, bmi))
                        .append(String.format("健康目标：%s | 目标体重：%s | 活动水平：%s\n", goalText, targetW, actText));

                // 近30天体重变化
                List<WeightLog> wTrend = healthProfileService.getWeightTrend(userId, 30);
                if (wTrend.size() >= 2) {
                    double diff = wTrend.get(wTrend.size() - 1).getWeight().doubleValue()
                            - wTrend.get(0).getWeight().doubleValue();
                    sb.append(String.format("近30天体重变化：%s%.1fkg\n", diff >= 0 ? "+" : "", diff));
                }
                sb.append("\n");
            }
        } catch (Exception e) {
            log.warn("[Chat] 加载健康档案失败 userId={}", userId);
        }

        // ── 近7天饮食 ─────────────────────────────────────────────────────────
        try {
            List<DietRecord> diet = dietRecordService.getUserDietRecords(
                    userId, today.minusDays(6), today);
            if (!diet.isEmpty()) {
                sb.append("【近7天饮食】\n");
                // 按日期聚合热量
                TreeMap<LocalDate, Double> calByDay = new TreeMap<>();
                diet.forEach(r -> calByDay.merge(r.getRecordDate(),
                        r.getCalories() == null ? 0 : r.getCalories().doubleValue(), Double::sum));
                calByDay.forEach((d, cal) ->
                        sb.append(String.format("  %s：%.0fkcal\n", d, cal)));
                // 今日明细
                diet.stream().filter(r -> today.equals(r.getRecordDate())).forEach(r ->
                        sb.append(String.format("  今日%s：%s %.0fkcal\n",
                                r.getMealType(), r.getFoodName(),
                                r.getCalories() == null ? 0 : r.getCalories().doubleValue())));
                sb.append("\n");
            }
        } catch (Exception e) {
            log.warn("[Chat] 加载饮食失败 userId={}", userId);
        }

        // ── 近7天运动 ─────────────────────────────────────────────────────────
        try {
            List<ExerciseRecord> ex = exerciseRecordService.getUserExerciseRecords(
                    userId, today.minusDays(6), today);
            if (!ex.isEmpty()) {
                sb.append("【近7天运动】\n");
                ex.forEach(r -> sb.append(String.format(
                        "  %s：%s %d分钟 强度%s 消耗%skcal\n",
                        r.getRecordDate(), r.getExerciseName(),
                        r.getDurationMin() == null ? 0 : r.getDurationMin(),
                        r.getIntensity() == null ? "未知" : r.getIntensity(),
                        r.getCaloriesBurned() == null ? "?" : r.getCaloriesBurned().toPlainString())));
                sb.append("\n");
            }
        } catch (Exception e) {
            log.warn("[Chat] 加载运动失败 userId={}", userId);
        }

        // ── 近7天睡眠 ─────────────────────────────────────────────────────────
        try {
            List<SleepRecord> sleep = sleepRecordService.getUserSleepRecords(
                    userId, today.minusDays(6), today);
            if (!sleep.isEmpty()) {
                sb.append("【近7天睡眠】\n");
                sleep.forEach(r -> {
                    double h = r.getDurationMin() == null ? 0 : r.getDurationMin() / 60.0;
                    String wake = (r.getWakeTimes() != null && r.getWakeTimes() > 0)
                            ? " 醒" + r.getWakeTimes() + "次" : "";
                    sb.append(String.format("  %s：%.1f小时 质量%d/5%s\n",
                            r.getSleepDate(), h,
                            r.getQuality() == null ? 0 : r.getQuality(), wake));
                });
                sb.append("\n");
            }
        } catch (Exception e) {
            log.warn("[Chat] 加载睡眠失败 userId={}", userId);
        }

        // ── 习惯打卡 ──────────────────────────────────────────────────────────
        try {
            List<Habit> habits = habitService.list(new LambdaQueryWrapper<Habit>()
                    .eq(Habit::getUserId, userId)
                    .eq(Habit::getStatus, 1)
                    .orderByAsc(Habit::getSort));
            if (!habits.isEmpty()) {
                sb.append("【习惯打卡（").append(habits.size()).append("个）】\n");
                habits.forEach(h -> {
                    int streak = habitLogService.calcConsecutiveDays(userId, h.getId());
                    sb.append(String.format("  %s %s：目标%d天 连续%d天\n",
                            h.getIcon(), h.getName(), h.getTargetDays(), streak));
                });
                sb.append("\n");
            }
        } catch (Exception e) {
            log.warn("[Chat] 加载习惯失败 userId={}", userId);
        }

        sb.append("【回答要求】基于真实数据作答；数据为空时引导用户去记录；")
                .append("200字以内；适当使用 emoji；用中文回答。");

        return sb.toString();
    }

    // =========================================================================
    // 智谱 AI 调用
    // =========================================================================

    @SuppressWarnings("unchecked")
    private String callZhipuAi(List<Map<String, String>> messages, Long userId) {
        if (zhipuApiKey == null || zhipuApiKey.isBlank()) {
            log.warn("[Chat] zhipu.api-key 未配置 userId={}", userId);
            return "AI 服务暂未配置，请设置 zhipu.api-key 🔧";
        }
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(zhipuApiKey);

            Map<String, Object> body = new HashMap<>();
            body.put("model",       ZHIPU_MODEL);
            body.put("messages",    messages);
            body.put("max_tokens",  800);
            body.put("temperature", 0.7);

            ResponseEntity<Map> resp = restTemplate.postForEntity(
                    ZHIPU_API_URL, new HttpEntity<>(body, headers), Map.class);

            if (resp.getBody() == null) throw new RuntimeException("响应体为空");
            List<Map<String, Object>> choices =
                    (List<Map<String, Object>>) resp.getBody().get("choices");
            if (choices == null || choices.isEmpty()) throw new RuntimeException("choices 为空");
            Map<String, Object> msg = (Map<String, Object>) choices.get(0).get("message");
            return String.valueOf(msg.get("content")).trim();

        } catch (Exception e) {
            log.error("[Chat] 智谱AI调用失败 userId={} err={}", userId, e.getMessage(), e);
            return "AI 助手暂时无法响应，请稍后重试 🌿";
        }
    }

    // =========================================================================
    // 工具
    // =========================================================================

    private ChatMessageVo toMsgVo(AiChat msg) {
        ChatMessageVo vo = new ChatMessageVo();
        vo.setId(msg.getId());
        vo.setRole(msg.getRole());
        vo.setContent(msg.getContent());
        if (msg.getCreatedAt() != null) {
            boolean isToday = msg.getCreatedAt().toLocalDate().equals(LocalDate.now());
            vo.setTime(msg.getCreatedAt().format(isToday ? FMT_HM : FMT_MMDD));
        }
        return vo;
    }
}