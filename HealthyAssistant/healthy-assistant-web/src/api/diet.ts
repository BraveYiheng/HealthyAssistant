import http from './http'
import type { ApiResponse } from './auth'

// ── 对应后端 DietTodayVo.DietItemVo ──────────────────────────────────────
export interface DietItemVo {
  id:       number
  foodName: string
  amount:   string | null
  calories: number | null
  proteinG: number | null
  carbG:    number | null
  fatG:     number | null
}

// ── 对应后端 DietTodayVo ──────────────────────────────────────────────────
export interface DietTodayVo {
  meals:         Record<string, DietItemVo[]>  // key: breakfast/lunch/dinner/snack
  totalProtein:  number
  totalCarb:     number
  totalFat:      number
  totalCalories: number
  aiAdvice:      string | null
}

// ── 对应后端 DietDayVo ────────────────────────────────────────────────────
export interface DietDayVo {
  date:     string
  calories: number
  protein:  number
  carb:     number
  fat:      number
}

// ── AI 计算营养返回结构 ────────────────────────────────────────────────────
export interface NutritionResult {
  calories: number
  proteinG: number
  carbG:    number
  fatG:     number
}

/** GET /v1/diet/today — 今日饮食总览（按餐次分组 + 营养汇总） */
export function getDietTodayApi() {
  return http.get<ApiResponse<DietTodayVo>>('/v1/diet/today')
}

/** POST /v1/diet/record — 新增饮食记录（注意：单数 record，不是 records） */
export function addDietRecordApi(data: {
  mealType: string
  foodName: string
  amount:   string
}) {
  return http.post<ApiResponse<DietItemVo>>('/v1/diet/record', data)
}

/** DELETE /v1/diet/record/{id} — 删除记录（单数 record） */
export function deleteDietRecordApi(id: number) {
  return http.delete<ApiResponse<null>>(`/v1/diet/record/${id}`)
}

/** POST /v1/diet/calc-nutrition — AI 实时计算食物营养（弹窗预览用） */
export function calcNutritionApi(foodName: string, amount: string) {
  return http.post<ApiResponse<NutritionResult>>('/v1/diet/calc-nutrition', { foodName, amount })
}

/** GET /v1/diet/trend — 近7天每日热量趋势 */
export function getDietTrendApi() {
  return http.get<ApiResponse<DietDayVo[]>>('/v1/diet/trend')
}

/** POST /v1/diet/ai-advice — 获取 AI 饮食建议（返回 HTML 字符串） */
export function getDietAiAdviceApi() {
  return http.post<ApiResponse<string>>('/v1/diet/ai-advice')
}