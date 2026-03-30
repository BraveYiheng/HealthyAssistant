import http from './http'
import type { ApiResponse } from './auth'

// ── 对应后端 HealthProfileVo ──────────────────────────────────────────────
// GET /v1/profile 返回此结构
// weight / bmi 来自 weight_log 最新快照，后端回填
export interface ProfileForm {
  birthDate?:     string         // yyyy-MM-dd
  gender?:        number         // 0-保密 1-男 2-女
  height?:        number         // cm
  weight?:        number         // kg，最新体重快照（form 回显 + BMI 首屏计算用）
  bmi?:           number         // 后端计算好的 BMI，首屏回显（用户修改后前端实时覆盖）
  targetWeight?:  number         // kg
  activityLevel?: string         // sedentary / light / moderate / active
  goal?:          string         // 中文标签：减重 / 保持体重 / 增肌 / 提升体能
  // 只读回填字段
  healthScore?:   number | null  // AI 综合评分，未评估为 null
  aiAssessment?:  string | null  // AI 报告 HTML，未评估为 null
}

// ── PUT /v1/profile 请求体 ────────────────────────────────────────────────
// weight 有值时后端自动写 weight_log 快照（同日覆盖）
// 仅修改活动水平等非体重字段时，weight 可不传
export interface ProfileSaveRequest {
  birthDate?:     string
  gender?:        number
  height?:        number
  weight?:        number         // 当次体重，触发 weight_log 快照写入
  targetWeight?:  number
  activityLevel?: string
  goal?:          string         // 中文标签，后端负责映射为 DB 枚举值
}

// ── 对应后端 AssessResultVo ───────────────────────────────────────────────
// POST /v1/profile/ai-assess 返回此结构
export interface AssessResult {
  score:   number | null   // 0-100，评估失败为 null
  report:  string | null   // HTML 格式评估报告，v-html 渲染
  badges:  string[]        // 状态徽章，如 ["体重优","睡眠良","运动待加强"]
}

/** GET /v1/profile — 获取档案（含最新体重快照，页面初始化回显） */
export function getProfileApi() {
  return http.get<ApiResponse<ProfileForm>>('/v1/profile')
}

/** PUT /v1/profile — 保存档案，weight 有值时触发 weight_log 快照写入 */
export function saveProfileApi(data: ProfileSaveRequest) {
  return http.put<ApiResponse<null>>('/v1/profile', data)
}

/** POST /v1/profile/ai-assess — AI 综合评估（返回评分 + 报告 + 徽章） */
export function runAiAssessApi() {
  return http.post<ApiResponse<AssessResult>>('/v1/profile/ai-assess')
}