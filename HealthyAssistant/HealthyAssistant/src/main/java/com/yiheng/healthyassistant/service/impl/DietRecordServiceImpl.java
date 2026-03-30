package com.yiheng.healthyassistant.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.yiheng.healthyassistant.dto.DietRecordDto;
import com.yiheng.healthyassistant.entity.DietRecord;
import com.yiheng.healthyassistant.entity.HealthProfile;
import com.yiheng.healthyassistant.entity.WeightLog;
import com.yiheng.healthyassistant.mapper.DietRecordMapper;
import com.yiheng.healthyassistant.mapper.HealthProfileMapper;
import com.yiheng.healthyassistant.mapper.WeightLogMapper;
import com.yiheng.healthyassistant.service.IDietRecordService;
import com.yiheng.healthyassistant.vo.dashboard.NutritionTodayVo;
import com.yiheng.healthyassistant.vo.diet.DietDayVo;
import com.yiheng.healthyassistant.vo.diet.DietTodayVo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.Period;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

import com.fasterxml.jackson.databind.ObjectMapper;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 饮食管理服务实现
 *
 * @author 梁毅恒
 */
@Slf4j
@Service
public class DietRecordServiceImpl extends ServiceImpl<DietRecordMapper, DietRecord>
        implements IDietRecordService {

    private static final DateTimeFormatter FMT_MD = DateTimeFormatter.ofPattern("MM-dd");
    private static final List<String> MEAL_ORDER = List.of("breakfast", "lunch", "dinner", "snack");

    // ── 智谱 AI ───────────────────────────────────────────────────────────────
    @Value("${zhipu.api-key:}")
    private String zhipuApiKey;

    private static final String ZHIPU_API_URL = "https://open.bigmodel.cn/api/paas/v4/chat/completions";
    private static final String ZHIPU_MODEL   = "glm-4-flash";

    private final RestTemplate restTemplate = new RestTemplate();

    @Autowired
    private HealthProfileMapper healthProfileMapper;

    @Autowired
    private WeightLogMapper weightLogMapper;

    // ── 饮食管理模块 ─────────────────────────────────────────────

    @Override
    public DietTodayVo getTodayOverview(Long userId) {
        List<DietRecord> records = getUserDietRecords(userId, LocalDate.now(), LocalDate.now());

        // 按餐次分组并转换为 DietItemVo
        Map<String, List<DietTodayVo.DietItemVo>> meals = new LinkedHashMap<>();
        for (String mealType : MEAL_ORDER) {
            meals.put(mealType, new ArrayList<>());
        }
        for (DietRecord r : records) {
            String type = r.getMealType();
            meals.computeIfAbsent(type, k -> new ArrayList<>()).add(toItemVo(r));
        }

        // 汇总营养
        BigDecimal protein  = BigDecimal.ZERO;
        BigDecimal carb     = BigDecimal.ZERO;
        BigDecimal fat      = BigDecimal.ZERO;
        BigDecimal calories = BigDecimal.ZERO;
        for (DietRecord r : records) {
            if (r.getProteinG()  != null) protein  = protein.add(r.getProteinG());
            if (r.getCarbG()     != null) carb     = carb.add(r.getCarbG());
            if (r.getFatG()      != null) fat      = fat.add(r.getFatG());
            if (r.getCalories()  != null) calories = calories.add(r.getCalories());
        }

        // 最新 AI 建议（取最后一条非空的 ai_advice）
        String aiAdvice = records.stream()
                .filter(r -> r.getAiAdvice() != null && !r.getAiAdvice().isBlank())
                .reduce((a, b) -> b)
                .map(DietRecord::getAiAdvice).orElse(null);

        DietTodayVo vo = new DietTodayVo();
        vo.setMeals(meals);
        vo.setTotalProtein(protein.setScale(1, RoundingMode.HALF_UP));
        vo.setTotalCarb(carb.setScale(1, RoundingMode.HALF_UP));
        vo.setTotalFat(fat.setScale(1, RoundingMode.HALF_UP));
        vo.setTotalCalories(calories.setScale(1, RoundingMode.HALF_UP));
        vo.setAiAdvice(aiAdvice);
        return vo;
    }

    @Override
    public DietTodayVo.DietItemVo addRecord(Long userId, DietRecordDto dto) {
        DietRecord r = new DietRecord();
        r.setUserId(userId);
        r.setRecordDate(LocalDate.now());
        r.setMealType(dto.getMealType());
        r.setFoodName(dto.getFoodName());
        // 解析 amount 字符串中的数字，如 "150g" → 150
        if (dto.getAmount() != null) {
            String numStr = dto.getAmount().replaceAll("[^0-9.]", "");
            if (!numStr.isEmpty()) {
                r.setAmountG(new BigDecimal(numStr));
            }
        }
        r.setCalories(dto.getCalories());
        r.setProteinG(dto.getProteinG());
        r.setCarbG(dto.getCarbG());
        r.setFatG(dto.getFatG());
        this.save(r);
        return toItemVo(r);
    }

    @Override
    public void deleteRecord(Long userId, Long recordId) {
        DietRecord r = this.getById(recordId);
        if (r == null || !r.getUserId().equals(userId)) {
            throw new RuntimeException("记录不存在或无权限删除");
        }
        this.removeById(recordId);
    }

    @Override
    public List<DietDayVo> getCalorieTrend(Long userId, int days) {
        LocalDate today = LocalDate.now();
        LocalDate start = today.minusDays(days - 1L);
        List<DietRecord> records = getUserDietRecords(userId, start, today);

        // 按日期聚合
        Map<LocalDate, List<DietRecord>> byDate = records.stream()
                .collect(Collectors.groupingBy(DietRecord::getRecordDate));

        List<DietDayVo> trend = new ArrayList<>(days);
        for (int i = 0; i < days; i++) {
            LocalDate d = start.plusDays(i);
            List<DietRecord> dayRecords = byDate.getOrDefault(d, List.of());
            DietDayVo vo = new DietDayVo();
            vo.setDate(d.format(FMT_MD));
            vo.setCalories(sum(dayRecords, DietRecord::getCalories));
            vo.setProtein(sum(dayRecords,  DietRecord::getProteinG));
            vo.setCarb(sum(dayRecords,     DietRecord::getCarbG));
            vo.setFat(sum(dayRecords,      DietRecord::getFatG));
            trend.add(vo);
        }
        return trend;
    }

    @Override
    public String generateAiAdvice(Long userId) {
        // 1. 今日饮食记录
        List<DietRecord> records = getUserDietRecords(userId, LocalDate.now(), LocalDate.now());

        // 2. 健康档案
        HealthProfile profile = healthProfileMapper.selectOne(
                new LambdaQueryWrapper<HealthProfile>().eq(HealthProfile::getUserId, userId));

        // 3. weight_log 最新快照
        WeightLog latestWeight = weightLogMapper.selectOne(
                new LambdaQueryWrapper<WeightLog>()
                        .eq(WeightLog::getUserId, userId)
                        .orderByDesc(WeightLog::getLogDate)
                        .last("LIMIT 1"));

        String summary = buildAiSummary(records, profile, latestWeight);
        log.debug("[AI饮食] 摘要 userId={}: {}", userId, summary);

        if (zhipuApiKey == null || zhipuApiKey.isBlank()) {
            log.warn("[AI饮食] zhipu.api-key 未配置，降级占位 userId={}", userId);
            return buildFallbackAdvice(records);
        }

        try {
            String advice = callZhipuForAdvice(summary);
            log.info("[AI饮食] 调用成功 userId={}", userId);
            return advice;
        } catch (Exception e) {
            log.warn("[AI饮食] 调用失败，降级占位。userId={} err={}", userId, e.getMessage());
            return buildFallbackAdvice(records);
        }
    }

    /** 组装发给 AI 的用户数据摘要 */
    private String buildAiSummary(List<DietRecord> records, HealthProfile profile, WeightLog latest) {
        StringBuilder sb = new StringBuilder();
        sb.append("日期：").append(LocalDate.now()).append("\n\n");

        double totalCal  = records.stream().mapToDouble(r -> r.getCalories() == null ? 0 : r.getCalories().doubleValue()).sum();
        double totalPro  = records.stream().mapToDouble(r -> r.getProteinG()  == null ? 0 : r.getProteinG().doubleValue()).sum();
        double totalCarb = records.stream().mapToDouble(r -> r.getCarbG()     == null ? 0 : r.getCarbG().doubleValue()).sum();
        double totalFat  = records.stream().mapToDouble(r -> r.getFatG()      == null ? 0 : r.getFatG().doubleValue()).sum();

        sb.append("【今日饮食】\n");
        if (records.isEmpty()) {
            sb.append("暂无记录\n");
        } else {
            Map<String, List<DietRecord>> byMeal = records.stream()
                    .collect(Collectors.groupingBy(r -> r.getMealType() == null ? "other" : r.getMealType()));
            Map<String, String> label = Map.of(
                    "breakfast", "早餐", "lunch", "午餐", "dinner", "晚餐", "snack", "加餐");
            for (String key : MEAL_ORDER) {
                List<DietRecord> list = byMeal.get(key);
                if (list == null || list.isEmpty()) continue;
                sb.append(label.getOrDefault(key, key)).append("：");
                sb.append(list.stream()
                        .map(r -> r.getFoodName()
                                + (r.getAmountG() != null ? "(" + r.getAmountG().toPlainString() + "g)" : "")
                                + " " + (r.getCalories() != null ? r.getCalories().toPlainString() : "0") + "kcal")
                        .collect(Collectors.joining("、")));
                sb.append("\n");
            }
            sb.append(String.format("营养汇总：热量 %.0fkcal，蛋白质 %.1fg，碳水 %.1fg，脂肪 %.1fg\n",
                    totalCal, totalPro, totalCarb, totalFat));
        }

        sb.append("\n【用户健康信息】\n");
        if (profile != null) {
            if (profile.getBirthDate() != null) {
                sb.append("年龄：").append(Period.between(profile.getBirthDate(), LocalDate.now()).getYears()).append(" 岁\n");
            }
            if (profile.getGender()   != null) sb.append("性别：").append(profile.getGender() == 1 ? "男" : "女").append("\n");
            if (profile.getHeight()   != null) sb.append("身高：").append(profile.getHeight()).append(" cm\n");
            if (profile.getTargetWeight() != null) sb.append("目标体重：").append(profile.getTargetWeight()).append(" kg\n");
            if (profile.getHealthGoal() != null) {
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
                String al = switch (profile.getActivityLevel()) {
                    case "sedentary" -> "久坐";
                    case "light"     -> "轻度活动";
                    case "moderate"  -> "中度活动";
                    case "active"    -> "高度活动";
                    default          -> profile.getActivityLevel();
                };
                sb.append("活动水平：").append(al).append("\n");
            }
        } else {
            sb.append("暂无健康档案\n");
        }
        if (latest != null) {
            sb.append("当前体重：").append(latest.getWeight()).append(" kg");
            if (latest.getBmi() != null) sb.append("，BMI：").append(latest.getBmi());
            sb.append("\n");
        }
        return sb.toString();
    }

    /** 调用智谱 AI 生成饮食建议 */
    @SuppressWarnings("unchecked")
    private String callZhipuForAdvice(String summary) {
        String prompt = "你是一名专业营养师，请根据以下用户今日饮食数据和健康信息，给出个性化饮食建议。\n\n"
                + summary + "\n"
                + "【输出要求】直接输出 HTML，不要任何说明或 markdown 代码块：\n"
                + "- 段落标题：<strong style=\"color:#00e5a0\">标题</strong>\n"
                + "- 注意项：<span style=\"color:#f59e0b\">内容</span>\n"
                + "- 段落间用 <br><br> 分隔，总字数 150-250 字\n"
                + "- 结合用户的健康目标、当前体重和今日具体饮食给出针对性建议，不要泛泛而谈";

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
        if (choices == null || choices.isEmpty()) throw new RuntimeException("choices 为空");
        Map<String, Object> msg = (Map<String, Object>) choices.get(0).get("message");

        String raw = String.valueOf(msg.get("content")).trim();
        raw = raw.replace("```html", "").replace("```", "").trim();
        raw = raw.replace("\n", "<br>");
        while (raw.contains("<br><br><br>")) raw = raw.replace("<br><br><br>", "<br><br>");
        return raw;
    }

    /** AI 不可用时的占位建议 */
    private String buildFallbackAdvice(List<DietRecord> records) {
        if (records.isEmpty()) {
            return "<strong style=\"color:#00e5a0\">提示：</strong>今日暂无饮食记录，请先添加后再获取 AI 建议。";
        }
        double cal = records.stream().mapToDouble(r -> r.getCalories() == null ? 0 : r.getCalories().doubleValue()).sum();
        return "<strong style=\"color:#00e5a0\">今日摄入：</strong>共 " + (int) cal + " kcal。"
                + "<br><br><strong style=\"color:#00e5a0\">基础建议：</strong>"
                + "保持均衡饮食，优质蛋白质与蔬菜合理搭配。"
                + "<br><span style=\"color:#f59e0b\">全天饮水保持 2000ml 以上，晚餐后散步 15 分钟助消化。</span>";
    }

    // ── 数据看板（内部调用）─────────────────────────────────────

    @Override
    public NutritionTodayVo getTodayNutrition(Long userId) {
        List<DietRecord> records = getUserDietRecords(userId, LocalDate.now(), LocalDate.now());
        NutritionTodayVo vo = new NutritionTodayVo();
        vo.setProteinG(sum(records,  DietRecord::getProteinG));
        vo.setCarbG(sum(records,     DietRecord::getCarbG));
        vo.setFatG(sum(records,      DietRecord::getFatG));
        vo.setCalories(sum(records,  DietRecord::getCalories));
        return vo;
    }

    @Override
    public BigDecimal getDailyCaloriesTotal(Long userId, LocalDate date) {
        List<DietRecord> records = getUserDietRecords(userId, date, date);
        return sum(records, DietRecord::getCalories);
    }

    @Override
    public List<DietRecord> getUserDietRecords(Long userId, LocalDate startDate, LocalDate endDate) {
        if (userId == null) return List.of();
        return this.list(new LambdaQueryWrapper<DietRecord>()
                .eq(DietRecord::getUserId, userId)
                .between(DietRecord::getRecordDate, startDate, endDate)
                .orderByAsc(DietRecord::getRecordDate));
    }


    // ── AI 计算食物营养 ───────────────────────────────────────────────────────

    @Override
    @SuppressWarnings("unchecked")
    public Map<String, BigDecimal> calcNutrition(String foodName, String amount) {
        Map<String, BigDecimal> fallback = new java.util.HashMap<>();
        fallback.put("calories", BigDecimal.ZERO);
        fallback.put("proteinG", BigDecimal.ZERO);
        fallback.put("carbG",    BigDecimal.ZERO);
        fallback.put("fatG",     BigDecimal.ZERO);

        if (zhipuApiKey == null || zhipuApiKey.isBlank()) {
            log.warn("[AI营养计算] zhipu.api-key 未配置");
            return fallback;
        }

        String prompt = "你是专业营养数据库，根据食物名称和食用量，精确估算营养数据。\n"
                + "食物：" + foodName + "\n"
                + "食用量：" + (amount != null && !amount.isBlank() ? amount : "100g") + "\n\n"
                + "【输出要求】只返回一行JSON，不要任何说明或markdown，严格格式如下：\n"
                + "{\"calories\":165.0,\"proteinG\":31.0,\"carbG\":0.0,\"fatG\":3.6}";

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
            String raw = String.valueOf(msg.get("content")).trim()
                    .replace("```json", "").replace("```", "").trim();

            ObjectMapper om = new ObjectMapper();
            Map<String, Object> parsed = om.readValue(raw, Map.class);

            Map<String, BigDecimal> result = new HashMap<>();
            result.put("calories", toBd(parsed.get("calories")));
            result.put("proteinG", toBd(parsed.get("proteinG")));
            result.put("carbG",    toBd(parsed.get("carbG")));
            result.put("fatG",     toBd(parsed.get("fatG")));
            log.info("[AI营养计算] {} {} → cal={} pro={} carb={} fat={}",
                    foodName, amount,
                    result.get("calories"), result.get("proteinG"),
                    result.get("carbG"), result.get("fatG"));
            return result;

        } catch (Exception e) {
            log.warn("[AI营养计算] 失败 food={} amount={} err={}", foodName, amount, e.getMessage());
            return fallback;
        }
    }

    /** Object → BigDecimal 安全转换，保留1位小数 */
    private BigDecimal toBd(Object v) {
        if (v == null) return BigDecimal.ZERO;
        try { return new BigDecimal(v.toString()).setScale(1, RoundingMode.HALF_UP); }
        catch (Exception e) { return BigDecimal.ZERO; }
    }

    // ── 内部工具 ─────────────────────────────────────────────────

    private DietTodayVo.DietItemVo toItemVo(DietRecord r) {
        DietTodayVo.DietItemVo vo = new DietTodayVo.DietItemVo();
        vo.setId(r.getId());
        vo.setFoodName(r.getFoodName());
        // amount 返回原始字符串（带单位）
        vo.setAmount(r.getAmountG() != null ? r.getAmountG().toPlainString() + "g" : null);
        vo.setCalories(r.getCalories());
        vo.setProteinG(r.getProteinG());
        vo.setCarbG(r.getCarbG());
        vo.setFatG(r.getFatG());
        return vo;
    }

    /** 对列表某字段求和，null 值跳过，结果保留1位小数 */
    private <T> BigDecimal sum(List<T> list, java.util.function.Function<T, BigDecimal> getter) {
        BigDecimal total = BigDecimal.ZERO;
        for (T item : list) {
            BigDecimal v = getter.apply(item);
            if (v != null) total = total.add(v);
        }
        return total.setScale(1, RoundingMode.HALF_UP);
    }
}