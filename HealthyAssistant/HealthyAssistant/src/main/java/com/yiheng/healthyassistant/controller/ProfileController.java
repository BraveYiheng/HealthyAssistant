package com.yiheng.healthyassistant.controller;

import com.yiheng.healthyassistant.common.ApiResponse;
import com.yiheng.healthyassistant.entity.HealthProfile;
import com.yiheng.healthyassistant.entity.WeightLog;
import com.yiheng.healthyassistant.security.SecurityUtil;
import com.yiheng.healthyassistant.service.IHealthProfileService;
import com.yiheng.healthyassistant.vo.assess.AssessResultVo;
import com.yiheng.healthyassistant.vo.assess.HealthProfileVo;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * 健康档案 + AI 综合评估 API
 *
 * GET  /v1/profile           — 获取档案（含最新体重快照）
 * PUT  /v1/profile           — 保存档案（upsert weight_log 今日快照）
 * POST /v1/profile/ai-assess — 触发 AI 评估（调用 Gemini，结果写库后返回）
 *
 * @author 梁毅恒
 */
@RestController
@RequestMapping("/v1/profile")
@RequiredArgsConstructor
public class ProfileController {

    private final IHealthProfileService profileService;

    // ── GET /v1/profile ──────────────────────────────────────────────────────
    @GetMapping
    public ApiResponse<HealthProfileVo> getProfile() {
        Long userId = SecurityUtil.getCurrentUserId();
        HealthProfile p = profileService.getUserProfile(userId);

        HealthProfileVo vo = (p != null) ? toVo(p) : new HealthProfileVo();

        // 从 weight_log 近30天趋势取最新一条，回填 weight + bmi
        List<WeightLog> trend = profileService.getWeightTrend(userId, 30);
        if (!trend.isEmpty()) {
            WeightLog latest = trend.get(trend.size() - 1);
            vo.setWeight(latest.getWeight());
            vo.setBmi(latest.getBmi());
        }

        return ApiResponse.success(vo);
    }

    // ── PUT /v1/profile ──────────────────────────────────────────────────────
    @PutMapping
    public ApiResponse<Void> saveProfile(@RequestBody ProfileRequest req) {
        Long userId = SecurityUtil.getCurrentUserId();

        HealthProfile profile = new HealthProfile();
        if (req.getBirthDate()     != null) profile.setBirthDate(LocalDate.parse(req.getBirthDate()));
        if (req.getGender()        != null) profile.setGender(req.getGender().byteValue());
        if (req.getHeight()        != null) profile.setHeight(req.getHeight());
        if (req.getTargetWeight()  != null) profile.setTargetWeight(req.getTargetWeight());
        if (req.getActivityLevel() != null) profile.setActivityLevel(req.getActivityLevel());
        if (req.getGoal()          != null) profile.setHealthGoal(goalToDb(req.getGoal()));

        profileService.saveProfile(userId, profile, req.getWeight());
        return ApiResponse.success(null);
    }

    // ── POST /v1/profile/ai-assess ───────────────────────────────────────────
    /**
     * Service 层写库后，这里读取最新 profile 并解析：
     *   ai_assessment 字段格式：<!--BADGES:标签1,标签2-->HTML报告内容
     *   → badges 解析出来单独返回给前端
     *   → report 剥离注释头后的纯 HTML 返回给前端
     */
    @PostMapping("/ai-assess")
    public ApiResponse<AssessResultVo> aiAssess() {
        Long userId = SecurityUtil.getCurrentUserId();
        profileService.runAiAssessment(userId);

        HealthProfile p = profileService.getUserProfile(userId);
        AssessResultVo vo = new AssessResultVo();

        if (p != null) {
            vo.setScore(p.getHealthScore() != null ? p.getHealthScore().intValue() : null);

            // 解析 ai_assessment：格式 = <!--BADGES:a,b,c-->HTML报告
            String raw = p.getAiAssessment();
            if (raw != null && raw.startsWith("<!--BADGES:")) {
                int end = raw.indexOf("-->");
                if (end > 0) {
                    // 提取 badges
                    String badgesStr = raw.substring("<!--BADGES:".length(), end).trim();
                    List<String> badges = Arrays.stream(badgesStr.split(","))
                            .map(String::trim)
                            .filter(s -> !s.isEmpty())
                            .toList();
                    vo.setBadges(badges);
                    // 剥离注释头，返回纯 HTML 报告
                    vo.setReport(raw.substring(end + 3).trim());
                } else {
                    vo.setReport(raw);
                    vo.setBadges(Collections.emptyList());
                }
            } else {
                vo.setReport(raw);
                vo.setBadges(Collections.emptyList());
            }
        }

        return ApiResponse.success(vo);
    }

    // ── 请求体 DTO ───────────────────────────────────────────────────────────
    @Data
    public static class ProfileRequest {
        private String     birthDate;
        private Integer    gender;
        private BigDecimal height;
        private BigDecimal weight;
        private BigDecimal targetWeight;
        private String     activityLevel;
        private String     goal;
    }

    // ── 工具方法 ─────────────────────────────────────────────────────────────

    private static String goalToDb(String cn) {
        if (cn == null) return null;
        return switch (cn) {
            case "减重"    -> "lose_weight";
            case "保持体重" -> "maintain";
            case "增肌"    -> "gain_muscle";
            case "提升体能" -> "improve_fitness";
            default        -> cn;
        };
    }

    private static String goalToCn(String db) {
        if (db == null) return null;
        return switch (db) {
            case "lose_weight"     -> "减重";
            case "maintain"        -> "保持体重";
            case "gain_muscle"     -> "增肌";
            case "improve_fitness" -> "提升体能";
            default                -> db;
        };
    }

    private static HealthProfileVo toVo(HealthProfile p) {
        HealthProfileVo vo = new HealthProfileVo();
        vo.setBirthDate(p.getBirthDate()  != null ? p.getBirthDate().toString() : null);
        vo.setGender(p.getGender()        != null ? p.getGender().intValue()    : null);
        vo.setHeight(p.getHeight());
        vo.setTargetWeight(p.getTargetWeight());
        vo.setActivityLevel(p.getActivityLevel());
        vo.setGoal(goalToCn(p.getHealthGoal()));
        vo.setHealthScore(p.getHealthScore() != null ? p.getHealthScore().intValue() : null);

        // GET 接口回显时，aiAssessment 也需要剥离 badges 注释头，只返回 HTML 报告
        String raw = p.getAiAssessment();
        if (raw != null && raw.startsWith("<!--BADGES:")) {
            int end = raw.indexOf("-->");
            vo.setAiAssessment(end > 0 ? raw.substring(end + 3).trim() : raw);
        } else {
            vo.setAiAssessment(raw);
        }
        return vo;
    }
}