package com.yiheng.healthyassistant.vo.assess;

import lombok.Data;
import java.util.List;

/**
 * AI 综合健康评估结果 VO（POST /v1/profile/ai-assess 响应体）
 *
 * 与前端 assess.ts AssessResult 接口一一对应：
 *   score   → aiScore.value   右侧 AI 评分卡片数字
 *   report  → aiReport.value  下方评估报告区域（v-html 渲染 HTML 字符串）
 *   badges  → aiBadges.value  评分卡片下方状态徽章（最多3个，颜色按索引%3循环）
 *
 * @author 梁毅恒
 */
@Data
public class AssessResultVo {

    /**
     * AI 综合健康评分 0-100
     * 评估失败或未评估时为 null，前端显示"—"
     */
    private Integer score;

    /**
     * AI 评估报告，HTML 格式字符串
     * 前端使用 v-html 渲染，支持 <strong>、<br> 等标签
     * 示例："<strong>综合结论：</strong>整体良好...<br><br><strong>建议：</strong>..."
     */
    private String report;

    /**
     * 状态徽章列表，例如 ["体重优", "睡眠良", "运动待加强"]
     * 前端按 index % 3 循环使用 badge-green / badge-blue / badge-orange 样式
     * 空列表时前端显示"点击 AI 综合评估获取评分"占位文字
     */
    private List<String> badges;
}