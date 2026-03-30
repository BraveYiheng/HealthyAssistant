package com.yiheng.healthyassistant.controller;

import com.yiheng.healthyassistant.common.ApiResponse;
import com.yiheng.healthyassistant.dto.DietRecordDto;
import com.yiheng.healthyassistant.security.SecurityUtil;
import com.yiheng.healthyassistant.service.IDietRecordService;
import com.yiheng.healthyassistant.vo.diet.DietDayVo;
import com.yiheng.healthyassistant.vo.diet.DietTodayVo;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 饮食管理 API
 * 对应模块：【饮食管理】
 *
 * @author 梁毅恒
 */
@RestController
@RequestMapping("/v1/diet")
@RequiredArgsConstructor
public class DietController {

    private final IDietRecordService dietService;

    /** GET /v1/diet/today — 今日饮食总览（初始化页面）*/
    @GetMapping("/today")
    public ApiResponse<DietTodayVo> getToday() {
        Long userId = SecurityUtil.getCurrentUserId();
        return ApiResponse.success(dietService.getTodayOverview(userId));
    }

    /** POST /v1/diet/record — 添加食物记录（前端只传名称+用量，营养由 AI 自动计算）*/
    @PostMapping("/record")
    public ApiResponse<DietTodayVo.DietItemVo> addRecord(@RequestBody DietRecordDto dto) {
        Long userId = SecurityUtil.getCurrentUserId();

        // 前端未传营养数据时，调 AI 自动计算后回填
        boolean noNutrition = dto.getCalories() == null
                && dto.getProteinG() == null
                && dto.getCarbG()    == null
                && dto.getFatG()     == null;
        if (noNutrition && dto.getFoodName() != null && !dto.getFoodName().isBlank()) {
            Map<String, BigDecimal> n = dietService.calcNutrition(dto.getFoodName(), dto.getAmount());
            dto.setCalories(n.get("calories"));
            dto.setProteinG(n.get("proteinG"));
            dto.setCarbG(n.get("carbG"));
            dto.setFatG(n.get("fatG"));
        }

        return ApiResponse.success(dietService.addRecord(userId, dto));
    }

    /** POST /v1/diet/calc-nutrition — AI 实时计算食物营养（前端弹窗预览用）
     *  请求体：{ "foodName": "鸡胸肉", "amount": "150g" }
     *  响应体：{ "calories": 165.0, "proteinG": 31.0, "carbG": 0.0, "fatG": 3.6 }
     */
    @PostMapping("/calc-nutrition")
    public ApiResponse<Map<String, BigDecimal>> calcNutrition(@RequestBody Map<String, String> body) {
        String foodName = body.getOrDefault("foodName", "");
        String amount   = body.getOrDefault("amount", "100g");
        return ApiResponse.success(dietService.calcNutrition(foodName, amount));
    }

    /** DELETE /v1/diet/record/{id} — 删除记录 */
    @DeleteMapping("/record/{id}")
    public ApiResponse<Void> deleteRecord(@PathVariable Long id) {
        Long userId = SecurityUtil.getCurrentUserId();
        dietService.deleteRecord(userId, id);
        return ApiResponse.success(null);
    }

    /** GET /v1/diet/trend — 近7天热量摄入趋势（图表）*/
    @GetMapping("/trend")
    public ApiResponse<List<DietDayVo>> getTrend() {
        Long userId = SecurityUtil.getCurrentUserId();
        return ApiResponse.success(dietService.getCalorieTrend(userId, 7));
    }

    /** POST /v1/diet/ai-advice — 获取 AI 饮食建议 */
    @PostMapping("/ai-advice")
    public ApiResponse<String> getAiAdvice() {
        Long userId = SecurityUtil.getCurrentUserId();
        return ApiResponse.success(dietService.generateAiAdvice(userId));
    }
}