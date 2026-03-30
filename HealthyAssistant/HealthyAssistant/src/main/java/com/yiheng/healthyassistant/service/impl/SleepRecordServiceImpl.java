package com.yiheng.healthyassistant.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yiheng.healthyassistant.dto.SleepRecordDto;
import com.yiheng.healthyassistant.entity.SleepRecord;
import com.yiheng.healthyassistant.mapper.SleepRecordMapper;
import com.yiheng.healthyassistant.service.ISleepRecordService;
import com.yiheng.healthyassistant.vo.sleep.SleepHistoryVo;
import com.yiheng.healthyassistant.vo.dashboard.SleepPointVo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 睡眠管理服务实现
 * - 同日保存自动 upsert（user_id + sleep_date 唯一）
 * - 接入智谱 AI（glm-4-flash）生成个性化睡眠分析
 *
 * @author 梁毅恒
 */
@Slf4j
@Service
public class SleepRecordServiceImpl extends ServiceImpl<SleepRecordMapper, SleepRecord>
        implements ISleepRecordService {

    private static final DateTimeFormatter FMT_MD = DateTimeFormatter.ofPattern("MM-dd");
    private static final DateTimeFormatter FMT_HM = DateTimeFormatter.ofPattern("HH:mm");
    private static final DateTimeFormatter FMT_DT = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm");

    // ── 智谱 AI ───────────────────────────────────────────────────────────────
    @Value("${zhipu.api-key:}")
    private String zhipuApiKey;

    private static final String ZHIPU_API_URL = "https://open.bigmodel.cn/api/paas/v4/chat/completions";
    private static final String ZHIPU_MODEL   = "glm-4-flash";

    private final RestTemplate restTemplate = new RestTemplate();

    // ── 睡眠管理模块 ─────────────────────────────────────────────

    /**
     * 保存或更新当日睡眠记录（upsert）
     * 同一用户同一日期只保留一条，重复提交自动覆盖。
     */
    @Override
    public SleepHistoryVo saveRecord(Long userId, SleepRecordDto dto) {
        LocalDateTime start = LocalDateTime.parse(dto.getBedTime(),  FMT_DT);
        LocalDateTime end   = LocalDateTime.parse(dto.getWakeTime(), FMT_DT);

        // sleep_date 取入睡时间的日期部分
        LocalDate sleepDate = start.toLocalDate();

        // duration_min 系统自动计算（防负值）
        long durationMin = ChronoUnit.MINUTES.between(start, end);
        if (durationMin < 0) durationMin = 0;

        // upsert：先查当日记录，存在则更新，否则新增
        SleepRecord record = this.getOne(new LambdaQueryWrapper<SleepRecord>()
                .eq(SleepRecord::getUserId, userId)
                .eq(SleepRecord::getSleepDate, sleepDate));
        if (record == null) {
            record = new SleepRecord();
            record.setUserId(userId);
            record.setSleepDate(sleepDate);
        }
        record.setSleepStart(start);
        record.setSleepEnd(end);
        record.setDurationMin((int) durationMin);
        record.setQuality(dto.getQuality() != null ? dto.getQuality() : 3);
        record.setWakeTimes(dto.getAwakenings() != null ? dto.getAwakenings() : 0);
        record.setNote(dto.getNote());
        this.saveOrUpdate(record);

        log.info("[SleepRecord] upsert userId={} date={} duration={}min quality={}",
                userId, sleepDate, durationMin, record.getQuality());
        return toHistoryVo(record, true);
    }

    /** 历史记录列表，按日期倒序，最多 limit 条 */
    @Override
    public List<SleepHistoryVo> getHistory(Long userId, int limit) {
        List<SleepRecord> list = this.list(new LambdaQueryWrapper<SleepRecord>()
                .eq(SleepRecord::getUserId, userId)
                .orderByDesc(SleepRecord::getSleepDate)
                .last("LIMIT " + limit));
        return list.stream()
                .map(r -> toHistoryVo(r, list.indexOf(r) == 0))
                .collect(Collectors.toList());
    }

    /**
     * AI 睡眠分析（POST /v1/sleep/ai-analysis）
     * 基于近 7 天真实数据调用智谱 AI，失败时降级为模板文案。
     */
    @Override
    public String generateAiAnalysis(Long userId) {
        List<SleepRecord> week = getUserSleepRecords(userId,
                LocalDate.now().minusDays(6), LocalDate.now());

        if (week.isEmpty()) {
            return "<span style=\"color:var(--text3)\">暂无睡眠记录，请先添加数据。</span>";
        }

        double avgHours = week.stream()
                .filter(r -> r.getDurationMin() != null)
                .mapToInt(SleepRecord::getDurationMin)
                .average().orElse(0) / 60.0;
        double avgQuality = week.stream()
                .filter(r -> r.getQuality() != null)
                .mapToInt(SleepRecord::getQuality)
                .average().orElse(0);

        // 组装摘要
        StringBuilder sb = new StringBuilder();
        sb.append("今天：").append(LocalDate.now()).append("\n\n");
        sb.append("【近7天睡眠记录】\n");
        for (SleepRecord r : week) {
            sb.append("- ").append(r.getSleepDate())
                    .append(" 入睡：").append(r.getSleepStart() != null ? r.getSleepStart().format(FMT_HM) : "--")
                    .append(" 起床：").append(r.getSleepEnd()   != null ? r.getSleepEnd().format(FMT_HM)   : "--")
                    .append(" 时长：").append(r.getDurationMin() != null ? round1(r.getDurationMin() / 60.0) : 0).append("h")
                    .append(" 质量：").append(r.getQuality() != null ? r.getQuality() : 3).append("/5")
                    .append(" 醒来：").append(r.getWakeTimes() != null ? r.getWakeTimes() : 0).append("次");
            if (r.getNote() != null && !r.getNote().isBlank())
                sb.append(" 备注：").append(r.getNote());
            sb.append("\n");
        }
        sb.append(String.format("\n近7天均值：睡眠 %.1f 小时，质量评分 %.1f/5\n", avgHours, avgQuality));

        log.debug("[AI睡眠分析] 摘要 userId={}: {}", userId, sb);

        if (zhipuApiKey == null || zhipuApiKey.isBlank()) {
            log.warn("[AI睡眠分析] zhipu.api-key 未配置，降级 userId={}", userId);
            return buildFallbackAnalysis(avgHours, avgQuality);
        }

        try {
            String analysis = callZhipuForAnalysis(sb.toString());
            // 持久化 AI 建议到最新一条记录
            SleepRecord latest = week.get(week.size() - 1);
            latest.setAiSuggestion(analysis);
            this.updateById(latest);
            log.info("[AI睡眠分析] 调用成功 userId={}", userId);
            return analysis;
        } catch (Exception e) {
            log.warn("[AI睡眠分析] 调用失败，降级。userId={} err={}", userId, e.getMessage());
            return buildFallbackAnalysis(avgHours, avgQuality);
        }
    }

    // ── 数据看板（内部调用）─────────────────────────────────────

    /** 近 N 天睡眠趋势，缺失日期补 0 */
    @Override
    public List<SleepPointVo> getSleepTrend(Long userId, int days) {
        LocalDate today = LocalDate.now();
        LocalDate start = today.minusDays(days - 1L);
        List<SleepRecord> records = getUserSleepRecords(userId, start, today);

        Map<LocalDate, SleepRecord> byDate = records.stream()
                .collect(Collectors.toMap(SleepRecord::getSleepDate, r -> r, (a, b) -> b));

        List<SleepPointVo> trend = new ArrayList<>(days);
        for (int i = 0; i < days; i++) {
            LocalDate d = start.plusDays(i);
            SleepRecord r = byDate.get(d);
            SleepPointVo p = new SleepPointVo();
            p.setDate(d.format(FMT_MD));
            p.setHours(r != null && r.getDurationMin() != null
                    ? round1(r.getDurationMin() / 60.0) : 0.0);
            p.setQuality(r != null && r.getQuality() != null ? r.getQuality() : 0);
            trend.add(p);
        }
        return trend;
    }

    @Override
    public List<SleepRecord> getUserSleepRecords(Long userId, LocalDate startDate, LocalDate endDate) {
        if (userId == null) return List.of();
        return this.list(new LambdaQueryWrapper<SleepRecord>()
                .eq(SleepRecord::getUserId, userId)
                .between(SleepRecord::getSleepDate, startDate, endDate)
                .orderByAsc(SleepRecord::getSleepDate));
    }

    // ── 智谱 AI 调用 ─────────────────────────────────────────────

    @SuppressWarnings("unchecked")
    private String callZhipuForAnalysis(String summary) {
        String prompt = "你是一名专业睡眠医学顾问，请根据以下用户近7天睡眠数据，生成个性化睡眠分析与改善建议。\n\n"
                + summary + "\n"
                + "【输出要求】直接输出 HTML，不要任何说明或 markdown 代码块：\n"
                + "- 段落标题：<strong style=\"color:#7c6af5\">标题</strong>\n"
                + "- 关键数据（如时长、评分）用：<strong style=\"color:#00e5a0\">数值</strong>\n"
                + "- 不同建议项使用 · 开头的行，每行后加 <br>\n"
                + "- 警告或注意事项用 <span style=\"color:#f59e0b\">内容</span> 标注\n"
                + "- 总字数 150-250 字，结合用户具体睡眠数据给出针对性分析，不要泛泛而谈";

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

    /** 无 AI Key 时的降级文案 */
    private String buildFallbackAnalysis(double avgHours, double avgQuality) {
        String hourColor  = avgHours >= 7 ? "#00e5a0" : "#f43f5e";
        String qualColor  = avgQuality >= 3.5 ? "#00e5a0" : "#f59e0b";
        String hourAdvice = avgHours < 7
                ? "<span style=\"color:#f59e0b\">⚠ 您的平均睡眠时长不足7小时，建议尽早就寝以保证充足休息。</span><br>"
                : "· 睡眠时长处于健康范围（7~9小时），请保持规律作息。<br>";

        return String.format(
                "<strong style=\"color:#7c6af5\">近7天睡眠总结</strong><br>"
                        + "平均睡眠 <strong style=\"color:%s\">%.1f 小时</strong>"
                        + "，质量评分 <strong style=\"color:%s\">%.1f/5</strong>。<br><br>"
                        + "<strong style=\"color:#7c6af5\">改善建议</strong><br>"
                        + "%s"
                        + "· 建议固定 23:00 前就寝，保持生物钟稳定。<br>"
                        + "· 睡前 1 小时减少蓝光暴露（手机/电脑），有助更快入睡。<br>"
                        + "· 睡前 10 分钟冥想或拉伸可有效提升睡眠质量。<br>"
                        + "· <span style=\"color:#f59e0b\">避免睡前饮酒、咖啡因摄入，以免影响深度睡眠。</span>",
                hourColor, avgHours, qualColor, avgQuality, hourAdvice
        );
    }

    // ── 内部工具 ─────────────────────────────────────────────────

    private SleepHistoryVo toHistoryVo(SleepRecord r, boolean includeAiSuggestion) {
        SleepHistoryVo vo = new SleepHistoryVo();
        vo.setId(r.getId());
        vo.setDate(r.getSleepDate()    != null ? r.getSleepDate().format(FMT_MD)    : null);
        vo.setBedTime(r.getSleepStart() != null ? r.getSleepStart().format(FMT_HM)  : null);
        vo.setWakeTime(r.getSleepEnd()  != null ? r.getSleepEnd().format(FMT_HM)    : null);
        vo.setHours(r.getDurationMin()  != null ? round1(r.getDurationMin() / 60.0) : 0.0);
        vo.setQuality(r.getQuality()    != null ? r.getQuality()                    : 0);
        vo.setWakeTimes(r.getWakeTimes() != null ? r.getWakeTimes()                 : 0);
        vo.setNote(r.getNote());
        vo.setAiSuggestion(includeAiSuggestion ? r.getAiSuggestion() : null);
        return vo;
    }

    private static double round1(double v) {
        return BigDecimal.valueOf(v).setScale(1, RoundingMode.HALF_UP).doubleValue();
    }
}