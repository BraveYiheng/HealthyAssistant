package com.yiheng.healthyassistant.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yiheng.healthyassistant.dto.ExerciseRecordDto;
import com.yiheng.healthyassistant.entity.ExerciseRecord;
import com.yiheng.healthyassistant.entity.HealthProfile;
import com.yiheng.healthyassistant.mapper.ExerciseRecordMapper;
import com.yiheng.healthyassistant.mapper.HealthProfileMapper;
import com.yiheng.healthyassistant.service.IExerciseRecordService;
import com.yiheng.healthyassistant.vo.exercise.ExerciseRecordVo;
import com.yiheng.healthyassistant.vo.exercise.ExerciseWeekStatsVo;
import com.yiheng.healthyassistant.vo.dashboard.ExercisePointVo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 运动管理服务实现
 *
 * @author 梁毅恒
 */
@Slf4j
@Service
public class ExerciseRecordServiceImpl extends ServiceImpl<ExerciseRecordMapper, ExerciseRecord>
        implements IExerciseRecordService {

    private static final DateTimeFormatter FMT_MD = DateTimeFormatter.ofPattern("MM-dd");

    // ── 智谱 AI ───────────────────────────────────────────────────────────────
    @Value("${zhipu.api-key:}")
    private String zhipuApiKey;

    private static final String ZHIPU_API_URL = "https://open.bigmodel.cn/api/paas/v4/chat/completions";
    private static final String ZHIPU_MODEL   = "glm-4-flash";

    private final RestTemplate restTemplate = new RestTemplate();

    @Autowired
    private HealthProfileMapper healthProfileMapper;

    /** MET 估算表（类型 → MET 值）*/
    private static final Map<String, Double> MET_MAP = Map.of(
            "walking", 3.5, "running", 8.0, "cycling", 6.0,
            "gym", 5.0, "yoga", 2.5, "other", 4.0
    );
    private static final double DEFAULT_WEIGHT_KG = 70.0;

    // ── 运动管理模块 ─────────────────────────────────────────────

    @Override
    public List<ExerciseRecordVo> getRecentRecords(Long userId, int limit) {
        LocalDate today = LocalDate.now();
        List<ExerciseRecord> list = this.list(new LambdaQueryWrapper<ExerciseRecord>()
                .eq(ExerciseRecord::getUserId, userId)
                .le(ExerciseRecord::getRecordDate, today)  // 限制条件：只查询今天及之前的数据
                .orderByDesc(ExerciseRecord::getRecordDate)
                .last("LIMIT " + limit));
        return list.stream().map(this::toVo).collect(Collectors.toList());
    }

    @Override
    public ExerciseRecordVo addRecord(Long userId, ExerciseRecordDto dto) {
        ExerciseRecord r = new ExerciseRecord();
        r.setUserId(userId);
        r.setRecordDate(LocalDate.now());
        r.setExerciseName(dto.getExerciseName() != null ? dto.getExerciseName()
                : dto.getExerciseType()); // name 为空时用 type
        r.setExerciseType(dto.getExerciseType());
        r.setDurationMin(dto.getDurationMin());
        r.setIntensity(dto.getIntensity());
        r.setSteps(dto.getSteps());
        r.setNote(dto.getNote());

        // calories 为空时按 MET 估算
        if (dto.getCaloriesBurned() != null) {
            r.setCaloriesBurned(dto.getCaloriesBurned());
        } else if (dto.getDurationMin() != null) {
            double met = MET_MAP.getOrDefault(dto.getExerciseType(), 4.0);
            double cal = met * DEFAULT_WEIGHT_KG * (dto.getDurationMin() / 60.0);
            r.setCaloriesBurned(BigDecimal.valueOf(cal).setScale(1, RoundingMode.HALF_UP));
        }

        this.save(r);
        return toVo(r);
    }

    @Override
    public void deleteRecord(Long userId, Long recordId) {
        ExerciseRecord r = this.getById(recordId);
        if (r == null || !r.getUserId().equals(userId)) {
            throw new RuntimeException("记录不存在或无权限删除");
        }
        this.removeById(recordId);
    }

    @Override
    public ExerciseWeekStatsVo getWeekStats(Long userId) {
        // 本周一到今天
        LocalDate today  = LocalDate.now();
        LocalDate monday = today.with(DayOfWeek.MONDAY);
        List<ExerciseRecord> list = getUserExerciseRecords(userId, monday, today);

        int totalDuration = list.stream()
                .filter(r -> r.getDurationMin() != null)
                .mapToInt(ExerciseRecord::getDurationMin).sum();
        BigDecimal totalCalories = list.stream()
                .filter(r -> r.getCaloriesBurned() != null)
                .map(ExerciseRecord::getCaloriesBurned)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(1, RoundingMode.HALF_UP);

        ExerciseWeekStatsVo vo = new ExerciseWeekStatsVo();
        vo.setTotalDuration(totalDuration);
        vo.setTotalCalories(totalCalories);
        vo.setSessionCount(list.size());
        return vo;
    }

    @Override
    public String generateAiPlan(Long userId) {
        // 1. 本周运动数据
        LocalDate today  = LocalDate.now();
        LocalDate monday = today.with(DayOfWeek.MONDAY);
        List<ExerciseRecord> records = getUserExerciseRecords(userId, monday, today);
        ExerciseWeekStatsVo stats = getWeekStats(userId);

        // 2. 健康档案
        HealthProfile profile = healthProfileMapper.selectOne(
                new LambdaQueryWrapper<HealthProfile>().eq(HealthProfile::getUserId, userId));

        // 3. 组装摘要
        StringBuilder sb = new StringBuilder();
        sb.append("今天：").append(today).append("\n\n");
        sb.append("【本周运动记录（").append(monday).append(" 至今）】\n");
        if (records.isEmpty()) {
            sb.append("本周暂无运动记录\n");
        } else {
            for (ExerciseRecord r : records) {
                sb.append("- ").append(r.getRecordDate()).append(" ")
                        .append(r.getExerciseName() != null ? r.getExerciseName() : r.getExerciseType())
                        .append("（").append(r.getExerciseType()).append("）")
                        .append(" ").append(r.getDurationMin() != null ? r.getDurationMin() : 0).append("min")
                        .append(" ").append(r.getIntensity() != null ? r.getIntensity() : "").append("强度");
                if (r.getCaloriesBurned() != null)
                    sb.append(" 消耗").append(r.getCaloriesBurned()).append("kcal");
                sb.append("\n");
            }
        }
        sb.append("本周合计：").append(stats.getSessionCount()).append("次运动，")
                .append(stats.getTotalDuration()).append("min，消耗")
                .append(stats.getTotalCalories()).append("kcal\n\n");

        sb.append("【用户健康信息】\n");
        if (profile != null) {
            if (profile.getHeight()       != null) sb.append("身高：").append(profile.getHeight()).append("cm\n");
            if (profile.getTargetWeight() != null) sb.append("目标体重：").append(profile.getTargetWeight()).append("kg\n");
            if (profile.getHealthGoal()   != null) {
                String goal = switch (profile.getHealthGoal()) {
                    case "lose_weight"     -> "减重";
                    case "maintain"        -> "保持体重";
                    case "gain_muscle"     -> "增肌";
                    case "improve_fitness" -> "提升体能";
                    default                -> profile.getHealthGoal();
                };
                sb.append("健康目标：").append(goal).append("\n");
            }
            if (profile.getActivityLevel() != null) {
                sb.append("活动水平：").append(profile.getActivityLevel()).append("\n");
            }
        }

        log.debug("[AI运动计划] 摘要 userId={}: {}", userId, sb);

        if (zhipuApiKey == null || zhipuApiKey.isBlank()) {
            log.warn("[AI运动计划] zhipu.api-key 未配置，降级 userId={}", userId);
            return buildFallbackPlan(stats);
        }

        try {
            String plan = callZhipuForPlan(sb.toString());
            log.info("[AI运动计划] 调用成功 userId={}", userId);
            return plan;
        } catch (Exception e) {
            log.warn("[AI运动计划] 调用失败，降级。userId={} err={}", userId, e.getMessage());
            return buildFallbackPlan(stats);
        }
    }

    @SuppressWarnings("unchecked")
    private String callZhipuForPlan(String summary) {
        String prompt = "你是一名专业健身教练，请根据以下用户本周运动记录和健康信息，生成下周个性化运动计划。\n\n"
                + summary + "\n"
                + "【输出要求】直接输出 HTML，不要任何说明或 markdown 代码块：\n"
                + "- 段落标题：<strong style=\"color:#00e5a0\">标题</strong>\n"
                + "- 不同计划项使用 · 开头的行，每行后加 <br>\n"
                + "- 注意事项用 <span style=\"color:#f59e0b\">内容</span> 标注\n"
                + "- 总字数 150-250 字，结合用户具体的健康目标和本周实际运动情况给出针对性建议";

        Map<String, Object> message = new HashMap<>();
        message.put("role", "user");
        message.put("content", prompt);

        Map<String, Object> body = new HashMap<>();
        body.put("model", ZHIPU_MODEL);
        body.put("messages", List.of(message));
        body.put("stream", false);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(zhipuApiKey);

        ResponseEntity<Map> response = restTemplate.postForEntity(
                ZHIPU_API_URL, new HttpEntity<>(body, headers), Map.class);

        Map<String, Object> resp = response.getBody();
        if (resp == null) throw new RuntimeException("智谱AI 响应为空");
        List<Map<String, Object>> choices = (List<Map<String, Object>>) resp.get("choices");
        Map<String, Object> msg = (Map<String, Object>) choices.get(0).get("message");

        String raw = String.valueOf(msg.get("content")).trim();
        raw = raw.replace("```html", "").replace("```", "").trim();
        raw = raw.replace("\n", "<br>");
        while (raw.contains("<br><br><br>")) raw = raw.replace("<br><br><br>", "<br><br>");
        return raw;
    }

    private String buildFallbackPlan(ExerciseWeekStatsVo stats) {
        return "<strong style=\"color:#00e5a0\">本周总结：</strong>"
                + "已运动 " + stats.getSessionCount() + " 次，"
                + "消耗 " + stats.getTotalCalories() + " kcal。<br><br>"
                + "<strong style=\"color:#00e5a0\">下周计划：</strong><br>"
                + "· <strong>周一/四</strong> 力量训练 45min（中强度）<br>"
                + "· <strong>周二/五</strong> 有氧运动 30min（高强度）<br>"
                + "· <strong>周三</strong> 快走或瑜伽 30min（低强度）<br>"
                + "· <span style=\"color:#f59e0b\">周末保持至少 8000 步步数</span>";
    }

    // ── 数据看板（内部调用）─────────────────────────────────────

    @Override
    public List<ExercisePointVo> getExerciseTrend(Long userId, int days) {
        LocalDate today = LocalDate.now();
        LocalDate start = today.minusDays(days - 1L);
        List<ExerciseRecord> records = getUserExerciseRecords(userId, start, today);

        Map<LocalDate, Integer>  stepsByDate = new HashMap<>();
        Map<LocalDate, Double>   burnByDate  = new HashMap<>();
        for (ExerciseRecord r : records) {
            stepsByDate.merge(r.getRecordDate(),
                    r.getSteps() != null ? r.getSteps() : 0, Integer::sum);
            burnByDate.merge(r.getRecordDate(),
                    r.getCaloriesBurned() != null ? r.getCaloriesBurned().doubleValue() : 0.0, Double::sum);
        }

        List<ExercisePointVo> trend = new ArrayList<>(days);
        for (int i = 0; i < days; i++) {
            LocalDate d = start.plusDays(i);
            ExercisePointVo p = new ExercisePointVo();
            p.setDate(d.format(FMT_MD));
            p.setSteps(stepsByDate.getOrDefault(d, 0));
            p.setCaloriesBurned(round1(burnByDate.getOrDefault(d, 0.0)));
            trend.add(p);
        }
        return trend;
    }

    @Override
    public List<ExerciseRecord> getUserExerciseRecords(Long userId, LocalDate startDate, LocalDate endDate) {
        if (userId == null) return List.of();
        return this.list(new LambdaQueryWrapper<ExerciseRecord>()
                .eq(ExerciseRecord::getUserId, userId)
                .between(ExerciseRecord::getRecordDate, startDate, endDate)
                .orderByAsc(ExerciseRecord::getRecordDate));
    }


    // ── AI 估算运动消耗热量 ───────────────────────────────────────────────────

    @Override
    @SuppressWarnings("unchecked")
    public double calcCalories(String exerciseType, String exerciseName, int durationMin, String intensity) {
        // 先用 MET 公式本地估算作为兜底
        double met = MET_MAP.getOrDefault(exerciseType, 4.0);
        // 强度系数修正
        double intensityFactor = switch (intensity != null ? intensity : "moderate") {
            case "low"  -> 0.8;
            case "high" -> 1.2;
            default     -> 1.0;
        };
        double localEstimate = met * intensityFactor * DEFAULT_WEIGHT_KG * (durationMin / 60.0);

        if (zhipuApiKey == null || zhipuApiKey.isBlank()) {
            log.debug("[AI热量估算] Key未配置，使用本地MET估算: {}kcal", localEstimate);
            return Math.round(localEstimate * 10.0) / 10.0;
        }

        String prompt = "你是专业健身教练，请根据以下运动信息估算消耗热量。\n"
                + "运动类型：" + exerciseType + "\n"
                + "运动名称：" + (exerciseName != null && !exerciseName.isBlank() ? exerciseName : exerciseType) + "\n"
                + "运动时长：" + durationMin + "分钟\n"
                + "运动强度：" + (intensity != null ? intensity : "moderate") + "（low=低/moderate=中/high=高）\n"
                + "用户体重：70kg（默认）\n\n"
                + "【输出要求】只返回一个数字，表示消耗热量（kcal），保留1位小数，不要任何单位或说明。\n"
                + "示例：245.5";

        Map<String, Object> message = new HashMap<>();
        message.put("role", "user");
        message.put("content", prompt);

        Map<String, Object> body = new HashMap<>();
        body.put("model", ZHIPU_MODEL);
        body.put("messages", List.of(message));
        body.put("stream", false);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(zhipuApiKey);

        try {
            ResponseEntity<Map> response = restTemplate.postForEntity(
                    ZHIPU_API_URL, new HttpEntity<>(body, headers), Map.class);
            List<Map<String, Object>> choices = (List<Map<String, Object>>) response.getBody().get("choices");
            Map<String, Object> msg = (Map<String, Object>) choices.get(0).get("message");
            String raw = String.valueOf(msg.get("content")).trim().replaceAll("[^0-9.]", "");
            double result = Double.parseDouble(raw);
            log.info("[AI热量估算] {}×{}min/{} → {}kcal", exerciseType, durationMin, intensity, result);
            return Math.round(result * 10.0) / 10.0;
        } catch (Exception e) {
            log.warn("[AI热量估算] 失败，降级MET估算: {}kcal err={}", localEstimate, e.getMessage());
            return Math.round(localEstimate * 10.0) / 10.0;
        }
    }

    // ── 内部工具 ─────────────────────────────────────────────────

    private ExerciseRecordVo toVo(ExerciseRecord r) {
        ExerciseRecordVo vo = new ExerciseRecordVo();
        vo.setId(r.getId());
        vo.setDate(r.getRecordDate() != null ? r.getRecordDate().format(FMT_MD) : null);
        vo.setName(r.getExerciseName());
        vo.setType(r.getExerciseType());
        vo.setDuration(r.getDurationMin());
        vo.setCalories(r.getCaloriesBurned());
        vo.setIntensity(r.getIntensity());
        vo.setSteps(r.getSteps());
        return vo;
    }

    private static double round1(double v) {
        return BigDecimal.valueOf(v).setScale(1, RoundingMode.HALF_UP).doubleValue();
    }
}