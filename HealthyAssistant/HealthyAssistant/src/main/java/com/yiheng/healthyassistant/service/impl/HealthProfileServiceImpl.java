package com.yiheng.healthyassistant.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yiheng.healthyassistant.entity.HealthProfile;
import com.yiheng.healthyassistant.entity.WeightLog;
import com.yiheng.healthyassistant.mapper.HealthProfileMapper;
import com.yiheng.healthyassistant.mapper.WeightLogMapper;
import com.yiheng.healthyassistant.service.IHealthProfileService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;
import java.util.*;

/**
 * 健康档案服务实现
 *
 * AI 评估：调用智谱 AI GLM-4-Flash（永久免费）
 *   申请地址：https://bigmodel.cn → API Keys → 新建 API Key
 *   application.yml 配置：zhipu.api-key: 你的Key
 *
 * @author 梁毅恒
 */
@Slf4j
@Service
public class HealthProfileServiceImpl
        extends ServiceImpl<HealthProfileMapper, HealthProfile>
        implements IHealthProfileService {

    @Autowired
    private WeightLogMapper weightLogMapper;

    @Value("${zhipu.api-key:}")
    private String zhipuApiKey;

    // 智谱 AI 兼容 OpenAI 格式
    private static final String ZHIPU_API_URL = "https://open.bigmodel.cn/api/paas/v4/chat/completions";
    private static final String ZHIPU_MODEL   = "glm-4-flash";

    private final RestTemplate restTemplate = new RestTemplate();

    // ─── 健康评估模块 ─────────────────────────────────────────────────────────

    @Override
    public HealthProfile getUserProfile(Long userId) {
        if (userId == null) return null;
        return this.getOne(new LambdaQueryWrapper<HealthProfile>()
                .eq(HealthProfile::getUserId, userId));
    }

    /**
     * 保存档案 + 可选写入今日体重快照
     * 用 LambdaUpdateWrapper 精确更新，不覆盖 healthScore / aiAssessment
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveProfile(Long userId, HealthProfile incoming, BigDecimal weight) {
        LocalDateTime now = LocalDateTime.now();
        HealthProfile existing = getUserProfile(userId);

        if (existing == null) {
            incoming.setUserId(userId);
            incoming.setCreatedAt(now);
            incoming.setUpdatedAt(now);
            this.save(incoming);
        } else {
            LambdaUpdateWrapper<HealthProfile> uw = new LambdaUpdateWrapper<HealthProfile>()
                    .eq(HealthProfile::getId, existing.getId())
                    .set(HealthProfile::getUpdatedAt, now);
            if (incoming.getBirthDate()     != null) uw.set(HealthProfile::getBirthDate,    incoming.getBirthDate());
            if (incoming.getGender()        != null) uw.set(HealthProfile::getGender,        incoming.getGender());
            if (incoming.getHeight()        != null) uw.set(HealthProfile::getHeight,        incoming.getHeight());
            if (incoming.getTargetWeight()  != null) uw.set(HealthProfile::getTargetWeight,  incoming.getTargetWeight());
            if (incoming.getActivityLevel() != null) uw.set(HealthProfile::getActivityLevel, incoming.getActivityLevel());
            if (incoming.getHealthGoal()    != null) uw.set(HealthProfile::getHealthGoal,    incoming.getHealthGoal());
            this.update(uw);
        }

        if (weight == null || weight.compareTo(BigDecimal.ZERO) <= 0) return;

        BigDecimal height = (incoming.getHeight() != null && incoming.getHeight().compareTo(BigDecimal.ZERO) > 0)
                ? incoming.getHeight()
                : (existing != null ? existing.getHeight() : null);
        upsertTodayLog(userId, weight, calcBmi(height, weight));
    }

    // ─── AI 综合评估（智谱 AI GLM-4-Flash）──────────────────────────────────

    /**
     * 调用智谱 AI 生成健康评估，结果写入 health_profile 表：
     *   health_score   → 0-100 整数评分
     *   ai_assessment  → <!--BADGES:a,b,c-->HTML报告（Controller 层解析分离）
     */
    @Override
    public void runAiAssessment(Long userId) {
        HealthProfile profile = getUserProfile(userId);
        if (profile == null) return;

        List<WeightLog> trend = getWeightTrend(userId, 30);
        WeightLog latest = trend.isEmpty() ? null : trend.get(trend.size() - 1);
        String userSummary = buildUserSummary(profile, latest);

        int    healthScore = 78;
        String report      = buildFallbackReport(profile);
        String badgesRaw   = "整体良好,坚持运动,均衡饮食";

        if (zhipuApiKey != null && !zhipuApiKey.isBlank()) {
            try {
                Map<String, Object> aiResult = callZhipuApi(userSummary);

                String scoreStr = String.valueOf(aiResult.getOrDefault("score", "78")).trim();
                try {
                    healthScore = Math.min(100, Math.max(0, Integer.parseInt(scoreStr)));
                } catch (NumberFormatException ignore) {
                    log.warn("[AI评估] score 解析失败: {}", scoreStr);
                }

                String parsedReport = String.valueOf(aiResult.getOrDefault("report", "")).trim();
                String parsedBadges = String.valueOf(aiResult.getOrDefault("badges", "")).trim();
                if (!parsedReport.isEmpty()) report    = parsedReport;
                if (!parsedBadges.isEmpty()) badgesRaw = parsedBadges;

                log.info("[AI评估] 智谱AI 调用成功 userId={} score={}", userId, healthScore);
            } catch (Exception e) {
                log.warn("[AI评估] 智谱AI 调用失败，降级占位。userId={} err={}", userId, e.getMessage());
            }
        } else {
            log.warn("[AI评估] zhipu.api-key 未配置，使用占位内容。userId={}", userId);
        }

        // badges 嵌入报告头部，Controller 层解析后分离返回给前端
        String fullReport = "<!--BADGES:" + badgesRaw + "-->" + report;

        this.update(new LambdaUpdateWrapper<HealthProfile>()
                .eq(HealthProfile::getId,           profile.getId())
                .set(HealthProfile::getHealthScore,  (byte) healthScore)
                .set(HealthProfile::getAiAssessment, fullReport)
                .set(HealthProfile::getUpdatedAt,    LocalDateTime.now()));

        log.info("[AI评估] 完成写库 userId={} score={}", userId, healthScore);
    }

    // ─── 数据看板：体重趋势 ───────────────────────────────────────────────────

    @Override
    public List<WeightLog> getWeightTrend(Long userId, int days) {
        LocalDate today = LocalDate.now();
        LocalDate start = today.minusDays(days - 1L);

        List<WeightLog> records = weightLogMapper.selectList(
                new LambdaQueryWrapper<WeightLog>()
                        .eq(WeightLog::getUserId, userId)
                        .between(WeightLog::getLogDate, start, today)
                        .orderByAsc(WeightLog::getLogDate));

        if (records.isEmpty()) return Collections.emptyList();

        Map<LocalDate, WeightLog> byDate = new LinkedHashMap<>();
        for (WeightLog r : records) byDate.put(r.getLogDate(), r);

        BigDecimal lastWeight = records.get(0).getWeight();
        BigDecimal lastBmi    = records.get(0).getBmi() != null ? records.get(0).getBmi() : BigDecimal.ZERO;

        List<WeightLog> trend = new ArrayList<>(days);
        for (int i = 0; i < days; i++) {
            LocalDate d = start.plusDays(i);
            WeightLog r = byDate.get(d);
            if (r != null) {
                lastWeight = r.getWeight();
                if (r.getBmi() != null) lastBmi = r.getBmi();
            }
            WeightLog point = new WeightLog();
            point.setLogDate(d);
            point.setWeight(lastWeight);
            point.setBmi(lastBmi);
            trend.add(point);
        }
        return trend;
    }

    // ─── 私有：智谱 AI 调用 ───────────────────────────────────────────────────

    /** 组装用户健康数据摘要 */
    private String buildUserSummary(HealthProfile p, WeightLog latest) {
        StringBuilder sb = new StringBuilder();
        if (p.getBirthDate() != null) {
            sb.append("年龄：").append(Period.between(p.getBirthDate(), LocalDate.now()).getYears()).append(" 岁\n");
        }
        if (p.getGender() != null) {
            String g = switch (p.getGender().intValue()) { case 1 -> "男"; case 2 -> "女"; default -> "保密"; };
            sb.append("性别：").append(g).append("\n");
        }
        if (p.getHeight() != null)       sb.append("身高：").append(p.getHeight()).append(" cm\n");
        if (latest != null) {
            sb.append("当前体重：").append(latest.getWeight()).append(" kg\n");
            if (latest.getBmi() != null) sb.append("BMI：").append(latest.getBmi()).append("\n");
        }
        if (p.getTargetWeight() != null) sb.append("目标体重：").append(p.getTargetWeight()).append(" kg\n");
        if (p.getActivityLevel() != null) {
            String al = switch (p.getActivityLevel()) {
                case "sedentary" -> "久坐（几乎不运动）";
                case "light"     -> "轻度活动（每周1-2次）";
                case "moderate"  -> "中度活动（每周3-5次）";
                case "active"    -> "高度活动（每天运动）";
                default          -> p.getActivityLevel();
            };
            sb.append("活动水平：").append(al).append("\n");
        }
        if (p.getHealthGoal() != null) {
            String goal = switch (p.getHealthGoal()) {
                case "lose_weight"     -> "减重";
                case "maintain"        -> "保持体重";
                case "gain_muscle"     -> "增肌";
                case "improve_fitness" -> "提升体能";
                default                -> p.getHealthGoal();
            };
            sb.append("健康目标：").append(goal).append("\n");
        }
        return sb.toString();
    }

    /**
     * 调用智谱 AI chat/completions 接口
     * prompt 用普通字符串拼接，避免 text block 中的引号转义问题
     */
    @SuppressWarnings("unchecked")
    private Map<String, Object> callZhipuApi(String userSummary) {
        // 用 + 拼接字符串，所有双引号都用 \" 转义，不使用 text block
        String prompt = "你是一名专业健康顾问，请根据以下用户健康数据进行综合评估。\n\n"
                + "【用户数据】\n"
                + userSummary + "\n"
                + "【输出格式】严格按下面三行格式输出，不要任何多余内容：\n"
                + "SCORE: （0到100的整数）\n"
                + "BADGES: （2到4个状态标签，英文逗号分隔，每个不超过6个汉字）\n"
                + "REPORT:\n"
                + "（HTML格式报告正文，要求如下：\n"
                + "  - 每段标题用：<strong style=\"color:#00e5a0\">标题文字</strong>\n"
                + "  - 注意项文字用：<span style=\"color:#f59e0b\">文字</span>\n"
                + "  - 段落之间用 <br><br> 分隔\n"
                + "  - 字数200到400字\n"
                + "  - 必须包含：综合结论、BMI分析、运动建议、饮食建议、注意事项 五个段落）\n\n"
                + "【输出示例】\n"
                + "SCORE: 82\n"
                + "BADGES: 体重正常,运动待加强,饮食均衡\n"
                + "REPORT:\n"
                + "<strong style=\"color:#00e5a0\">综合结论：</strong>整体健康状况良好，各指标正常。"
                + "<br><br><strong style=\"color:#00e5a0\">BMI分析：</strong>BMI处于正常范围（18.5-23.9）。"
                + "<br><br><strong style=\"color:#00e5a0\">运动建议：</strong>"
                + "<span style=\"color:#f59e0b\">当前运动频率偏低，建议每周至少3次有氧运动。</span>"
                + "<br><br><strong style=\"color:#00e5a0\">饮食建议：</strong>保持均衡饮食，增加蛋白质摄入。"
                + "<br><br><strong style=\"color:#f59e0b\">注意事项：</strong>保证每晚7到8小时充足睡眠。";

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

        Map<String, Object> respBody = response.getBody();
        if (respBody == null) throw new RuntimeException("智谱AI 响应为空");

        List<Map<String, Object>> choices = (List<Map<String, Object>>) respBody.get("choices");
        if (choices == null || choices.isEmpty()) throw new RuntimeException("choices 为空");

        Map<String, Object> msgResp = (Map<String, Object>) choices.get(0).get("message");
        String rawText = String.valueOf(msgResp.get("content"));
        log.debug("[智谱AI] 原始响应：{}", rawText);

        return parseAiResponse(rawText);
    }

    /**
     * 解析 AI 三段式格式响应
     *   SCORE: 82
     *   BADGES: 体重正常,运动待加强
     *   REPORT:
     *   <HTML内容>
     */
    private Map<String, Object> parseAiResponse(String rawText) {
        Map<String, Object> result = new HashMap<>();
        if (rawText == null || rawText.isBlank()) return result;

        String[] lines = rawText.split("\n");
        StringBuilder reportBuilder = new StringBuilder();
        boolean inReport = false;

        for (String line : lines) {
            String trimmed = line.trim();
            if (trimmed.startsWith("SCORE:")) {
                result.put("score", trimmed.substring("SCORE:".length()).trim());
            } else if (trimmed.startsWith("BADGES:")) {
                result.put("badges", trimmed.substring("BADGES:".length()).trim());
            } else if (trimmed.startsWith("REPORT:")) {
                inReport = true;
            } else if (inReport) {
                reportBuilder.append(line).append("\n");
            }
        }

        String reportContent = reportBuilder.toString().trim();
        if (!reportContent.isEmpty()) {
            result.put("report", sanitizeReport(reportContent));
        }
        return result;
    }

    /**
     * 清洗 AI 返回的报告 HTML：
     *   1. 去掉 markdown 代码块标记 ```html ... ```
     *   2. 修正非法 <style="color:xxx">文字</style> → <span style="color:xxx">文字</span>
     *   3. <em> → <strong>，</em> → </strong>
     *   4. 换行 \n 转 <br>，超过两个连续 <br> 合并
     *
     * 用字符串方法处理，避免正则中引号转义问题
     */
    private String sanitizeReport(String html) {
        if (html == null || html.isBlank()) return "";

        // 1. 去掉 markdown 代码块
        html = html.replace("```html", "").replace("```", "");

        // 2. 修正非法 style 标签
        html = fixStyleTag(html);

        // 3. em → strong
        html = html.replace("<em>", "<strong>").replace("</em>", "</strong>");

        // 4. 换行转 <br>
        html = html.replace("\n", "<br>");

        // 5. 合并三个以上连续 <br>
        while (html.contains("<br><br><br>")) {
            html = html.replace("<br><br><br>", "<br><br>");
        }

        return html.trim();
    }

    /**
     * 修正 AI 生成的非法 style 标签（用字符串遍历，避免正则引号问题）：
     *   <style="color:#f59e0b">文字</style>  →  <span style="color:#f59e0b">文字</span>
     *   <style=color:#f59e0b>文字</style>    →  <span style="color:#f59e0b">文字</span>
     */
    private String fixStyleTag(String html) {
        String marker = "<style=";
        String closeTag = "</style>";
        StringBuilder sb = new StringBuilder();
        int i = 0;

        while (i < html.length()) {
            int start = html.indexOf(marker, i);
            if (start == -1) {
                sb.append(html, i, html.length());
                break;
            }
            sb.append(html, i, start);

            int gtPos = html.indexOf(">", start);
            if (gtPos == -1) {
                sb.append(html, start, html.length());
                break;
            }

            // 提取属性值，去掉引号
            String attr = html.substring(start + marker.length(), gtPos)
                    .replace("\"", "").replace("'", "").trim();

            int closePos = html.indexOf(closeTag, gtPos + 1);
            if (closePos == -1) {
                sb.append(html, start, html.length());
                break;
            }

            String inner = html.substring(gtPos + 1, closePos);
            sb.append("<span style=\"").append(attr).append("\">")
                    .append(inner)
                    .append("</span>");

            i = closePos + closeTag.length();
        }
        return sb.toString();
    }

    /** 降级占位报告（API Key 未配置或调用失败时使用）*/
    private String buildFallbackReport(HealthProfile p) {
        String goalText = p.getHealthGoal() == null ? "改善健康" : switch (p.getHealthGoal()) {
            case "lose_weight"     -> "减重";
            case "maintain"        -> "保持体重";
            case "gain_muscle"     -> "增肌";
            case "improve_fitness" -> "提升体能";
            default                -> "改善健康";
        };
        return "<strong style=\"color:#00e5a0\">综合评估结论：</strong>"
                + "您目前整体健康状况良好，当前目标为「" + goalText + "」，各项基础指标处于正常范围。"
                + "<br><br><strong style=\"color:#00e5a0\">体重管理：</strong>"
                + "建议维持每日 300~400 kcal 热量缺口，安全减重节奏为每月约 1 kg，避免过度节食。"
                + "<br><br><strong style=\"color:#00e5a0\">运动建议：</strong>"
                + "每周有氧 3 次（快走/骑行，每次 30 分钟）加力量训练 2 次，提升基础代谢。"
                + "<br><br><strong style=\"color:#00e5a0\">饮食建议：</strong>"
                + "以优质蛋白质为主，控制精制碳水，每日饮水 2000 ml 以上。"
                + "<br><br><strong style=\"color:#f59e0b\">注意事项：</strong>"
                + "固定 23:00 前就寝，睡前 1 小时减少屏幕使用，规律作息有助于激素平衡和体重管理。";
    }

    // ─── 私有：数据库工具 ─────────────────────────────────────────────────────

    private BigDecimal calcBmi(BigDecimal height, BigDecimal weight) {
        if (height == null || weight == null || height.compareTo(BigDecimal.ZERO) <= 0) return null;
        BigDecimal hM = height.divide(BigDecimal.valueOf(100), 4, RoundingMode.HALF_UP);
        return weight.divide(hM.multiply(hM), 1, RoundingMode.HALF_UP);
    }

    private void upsertTodayLog(Long userId, BigDecimal weight, BigDecimal bmi) {
        LocalDate today = LocalDate.now();
        int updated = weightLogMapper.update(null,
                new LambdaUpdateWrapper<WeightLog>()
                        .eq(WeightLog::getUserId,  userId)
                        .eq(WeightLog::getLogDate, today)
                        .set(WeightLog::getWeight, weight)
                        .set(WeightLog::getBmi,    bmi));
        if (updated == 0) {
            LocalDateTime now = LocalDateTime.now();
            WeightLog newLog = new WeightLog();
            newLog.setUserId(userId);
            newLog.setLogDate(today);
            newLog.setWeight(weight);
            newLog.setBmi(bmi);
            newLog.setCreatedAt(now);
            newLog.setUpdatedAt(now);
            weightLogMapper.insert(newLog);
        }
        log.debug("upsertTodayLog userId={} date={} weight={} bmi={} op={}",
                userId, today, weight, bmi, updated == 0 ? "INSERT" : "UPDATE");
    }
}