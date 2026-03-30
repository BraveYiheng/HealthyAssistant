package com.yiheng.healthyassistant.controller;

import com.yiheng.healthyassistant.common.ApiResponse;
import com.yiheng.healthyassistant.entity.*;
import com.yiheng.healthyassistant.security.SecurityUtil;
import com.yiheng.healthyassistant.service.*;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 数据看板 API
 * 对应模块：【数据看板】
 *
 * 数据来源：
 *   Stats 卡片   → weight_log 最新快照（体重/BMI）
 *                  + health_profile（目标体重/AI评分）
 *                  + sleep_record（最近一晚睡眠）
 *                  + diet_record（今日热量）
 *   体重趋势图   → weight_log（近30天，forward-fill，曲线连续）
 *   睡眠趋势图   → sleep_record（近7天）
 *   运动趋势图   → exercise_record（近7天，同日累加）
 *   营养分布图   → diet_record（今日汇总）
 *   打卡热力图   → habit_log（近90天）
 *
 * 修复说明：
 *   - profile.getHealthScore() 返回 Byte，直接 Integer.valueOf(Byte) 在 null 时抛 NPE，
 *     改为三目运算符安全转换
 *   - 所有可能为 null 的字段均做防御性处理，保证接口不因数据缺失而 500
 *
 * @author 梁毅恒
 */
@RestController
@RequestMapping("/v1/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final IHealthProfileService  healthProfileService;
    private final IDietRecordService     dietRecordService;
    private final IExerciseRecordService exerciseRecordService;
    private final ISleepRecordService    sleepRecordService;
    private final IHabitLogService       habitLogService;

    private static final DateTimeFormatter FMT_MD = DateTimeFormatter.ofPattern("MM-dd");

    @GetMapping("/overview")
    public ApiResponse<DashboardOverviewVo> getDashboardOverview() {

        Long userId = SecurityUtil.getCurrentUserId();
        if (userId == null) return ApiResponse.fail(401, "用户未登录");

        LocalDate today   = LocalDate.now();
        LocalDate start7  = today.minusDays(6);
        LocalDate start90 = today.minusDays(89);

        DashboardOverviewVo vo = new DashboardOverviewVo();

        // ── 1. 近30天体重趋势（来自 weight_log，forward-fill）──────────────────
        //    同日多次更新已在 Service 层 upsert，此处拿到的是每日最新值
        List<WeightLog> weightLogs = healthProfileService.getWeightTrend(userId, 30);
        // 取最后一个点作为 Stats 卡片的当前体重/BMI
        WeightLog latestLog = weightLogs.isEmpty() ? null : weightLogs.get(weightLogs.size() - 1);

        List<DashboardOverviewVo.WeightPoint> weightTrend = new ArrayList<>();
        for (WeightLog wl : weightLogs) {
            DashboardOverviewVo.WeightPoint p = new DashboardOverviewVo.WeightPoint();
            p.setDate(wl.getLogDate().format(FMT_MD));
            p.setWeight(wl.getWeight());
            p.setBmi(wl.getBmi() != null ? wl.getBmi() : BigDecimal.ZERO);
            weightTrend.add(p);
        }
        vo.setWeightTrend(weightTrend);

        // ── 2. 健康档案（目标体重 / AI评分）───────────────────────────────────
        HealthProfile profile = healthProfileService.getUserProfile(userId);

        // ── 3. 最近睡眠（Stats 卡片用最新一条）──────────────────────────────
        List<SleepRecord> sleepLast7 = sleepRecordService.getUserSleepRecords(userId, start7, today);
        SleepRecord latestSleep = sleepLast7.stream()
                .filter(r -> r.getDurationMin() != null)
                .max(Comparator.comparing(SleepRecord::getSleepDate))
                .orElse(null);

        // ── 4. 今日热量 ────────────────────────────────────────────────────────
        BigDecimal todayCalories = dietRecordService.getDailyCaloriesTotal(userId, today);

        // ── 组装 Stats 卡片 ────────────────────────────────────────────────────
        DashboardOverviewVo.Stats stats = new DashboardOverviewVo.Stats();
        stats.setWeight(latestLog    != null ? latestLog.getWeight()    : BigDecimal.ZERO);
        stats.setBmi(latestLog       != null ? latestLog.getBmi()        : BigDecimal.ZERO);
        stats.setTargetWeight(profile != null ? profile.getTargetWeight() : null);

        // 修复：getHealthScore() 返回 Byte，null 时直接 Integer.valueOf 会 NPE
        // 改为安全转换：Byte != null 才 intValue()
        stats.setHealthScore(profile != null && profile.getHealthScore() != null
                ? profile.getHealthScore().intValue() : null);

        stats.setSleepHours(latestSleep != null && latestSleep.getDurationMin() != null
                ? round1(latestSleep.getDurationMin() / 60.0) : 0.0);
        stats.setSleepQuality(latestSleep != null && latestSleep.getQuality() != null
                ? latestSleep.getQuality() : 0);
        stats.setCalories(todayCalories != null ? todayCalories : BigDecimal.ZERO);
        vo.setStats(stats);

        // ── 5. 近7天睡眠趋势 ──────────────────────────────────────────────────
        Map<LocalDate, SleepRecord> sleepByDate = sleepLast7.stream()
                .collect(Collectors.toMap(SleepRecord::getSleepDate, r -> r, (a, b) -> b));
        List<DashboardOverviewVo.SleepPoint> sleepTrend = new ArrayList<>(7);
        for (int i = 0; i < 7; i++) {
            LocalDate d   = start7.plusDays(i);
            SleepRecord r = sleepByDate.get(d);
            DashboardOverviewVo.SleepPoint p = new DashboardOverviewVo.SleepPoint();
            p.setDate(d.format(FMT_MD));
            p.setHours(r != null && r.getDurationMin() != null
                    ? round1(r.getDurationMin() / 60.0) : 0.0);
            p.setQuality(r != null && r.getQuality() != null ? r.getQuality() : 0);
            sleepTrend.add(p);
        }
        vo.setSleepTrend(sleepTrend);

        // ── 6. 近7天运动趋势（同日多条记录累加步数和消耗）────────────────────
        List<ExerciseRecord> exLast7 = exerciseRecordService.getUserExerciseRecords(userId, start7, today);
        Map<LocalDate, Integer> stepsByDate = new LinkedHashMap<>();
        Map<LocalDate, Double>  burnByDate  = new LinkedHashMap<>();
        for (ExerciseRecord r : exLast7) {
            LocalDate d = r.getRecordDate();
            stepsByDate.merge(d, r.getSteps()         != null ? r.getSteps()                          : 0,  Integer::sum);
            burnByDate.merge(d,  r.getCaloriesBurned() != null ? r.getCaloriesBurned().doubleValue()  : 0.0, Double::sum);
        }
        List<DashboardOverviewVo.ExercisePoint> exerciseTrend = new ArrayList<>(7);
        for (int i = 0; i < 7; i++) {
            LocalDate d = start7.plusDays(i);
            DashboardOverviewVo.ExercisePoint p = new DashboardOverviewVo.ExercisePoint();
            p.setDate(d.format(FMT_MD));
            p.setSteps(stepsByDate.getOrDefault(d, 0));
            p.setCaloriesBurned(round1(burnByDate.getOrDefault(d, 0.0)));
            exerciseTrend.add(p);
        }
        vo.setExerciseTrend(exerciseTrend);

        // ── 7. 今日营养汇总 ────────────────────────────────────────────────────
        List<DietRecord> todayDiet = dietRecordService.getUserDietRecords(userId, today, today);
        BigDecimal protein  = BigDecimal.ZERO;
        BigDecimal carb     = BigDecimal.ZERO;
        BigDecimal fat      = BigDecimal.ZERO;
        BigDecimal calories = BigDecimal.ZERO;
        for (DietRecord r : todayDiet) {
            if (r.getProteinG()  != null) protein  = protein.add(r.getProteinG());
            if (r.getCarbG()     != null) carb     = carb.add(r.getCarbG());
            if (r.getFatG()      != null) fat      = fat.add(r.getFatG());
            if (r.getCalories()  != null) calories = calories.add(r.getCalories());
        }
        DashboardOverviewVo.NutritionToday nutrition = new DashboardOverviewVo.NutritionToday();
        nutrition.setProteinG(protein.setScale(1,  RoundingMode.HALF_UP));
        nutrition.setCarbG(carb.setScale(1,        RoundingMode.HALF_UP));
        nutrition.setFatG(fat.setScale(1,          RoundingMode.HALF_UP));
        nutrition.setCalories(calories.setScale(1, RoundingMode.HALF_UP));
        vo.setNutritionToday(nutrition);

        // ── 8. 近90天习惯打卡热力图 ────────────────────────────────────────────
        List<HabitLog> doneLogs = habitLogService.getDoneLogsByDateRange(userId, start90, today);
        Map<LocalDate, Long> countByDate = doneLogs.stream()
                .collect(Collectors.groupingBy(HabitLog::getLogDate, Collectors.counting()));
        long maxCount = countByDate.values().stream().max(Long::compareTo).orElse(1L);

        List<DashboardOverviewVo.HeatmapCell> heatmap = new ArrayList<>(90);
        for (int i = 0; i < 90; i++) {
            LocalDate d     = start90.plusDays(i);
            long      count = countByDate.getOrDefault(d, 0L);
            int level = count > 0 ? (int) Math.max(1, Math.round(4.0 * count / maxCount)) : 0;
            DashboardOverviewVo.HeatmapCell cell = new DashboardOverviewVo.HeatmapCell();
            cell.setDate(d.toString());
            cell.setLevel(level);
            heatmap.add(cell);
        }
        vo.setHeatmap(heatmap);

        return ApiResponse.success(vo);
    }

    // ── VO 定义（与前端 dashboard.ts 接口一一对应）──────────────────────────

    @Data
    public static class DashboardOverviewVo {
        private Stats                stats;
        private List<WeightPoint>    weightTrend;
        private List<SleepPoint>     sleepTrend;
        private List<ExercisePoint>  exerciseTrend;
        private NutritionToday       nutritionToday;
        private List<HeatmapCell>    heatmap;

        @Data
        public static class Stats {
            private BigDecimal weight;        // 最新体重 kg（weight_log 最后一条）
            private BigDecimal bmi;           // 最新 BMI（weight_log 最后一条）
            private BigDecimal targetWeight;  // 目标体重（health_profile，可为 null）
            private Double     sleepHours;    // 最近一晚睡眠时长
            private Integer    sleepQuality;  // 最近一晚睡眠质量 1-5（0=无数据）
            private BigDecimal calories;      // 今日摄入热量
            private Integer    healthScore;   // AI 评分（health_profile，可为 null）
        }

        @Data
        public static class WeightPoint {
            private String     date;    // MM-dd 格式，ECharts X 轴
            private BigDecimal weight;
            private BigDecimal bmi;
        }

        @Data
        public static class SleepPoint {
            private String  date;
            private Double  hours;
            private Integer quality;
        }

        @Data
        public static class ExercisePoint {
            private String  date;
            private Integer steps;
            private Double  caloriesBurned;
        }

        @Data
        public static class NutritionToday {
            private BigDecimal proteinG;
            private BigDecimal carbG;
            private BigDecimal fatG;
            private BigDecimal calories;
        }

        @Data
        public static class HeatmapCell {
            private String  date;   // yyyy-MM-dd，前端 tooltip 用
            private Integer level;  // 0-4
        }
    }

    private static double round1(double v) {
        return BigDecimal.valueOf(v).setScale(1, RoundingMode.HALF_UP).doubleValue();
    }
}