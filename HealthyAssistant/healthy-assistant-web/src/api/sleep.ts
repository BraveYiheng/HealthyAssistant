import http from './http'

// ── VO / DTO 类型定义 ────────────────────────────────────────────────────────

/** 后端统一响应体（对应 ApiResponse.java） */
export interface ApiResponse<T> {
  code:      number
  message:   string
  data:      T
  timestamp: number
}

/** 保存睡眠记录请求体（对应 SleepRecordDto.java） */
export interface SleepRecordDto {
  bedTime:    string   // yyyy-MM-ddTHH:mm
  wakeTime:   string   // yyyy-MM-ddTHH:mm
  quality:    number   // 1-5
  awakenings: number   // 夜间醒来次数
  note?:      string
}

/** 睡眠历史记录条目（对应 SleepHistoryVo.java） */
export interface SleepHistoryVo {
  id:           number
  date:         string        // MM-dd
  bedTime:      string        // HH:mm
  wakeTime:     string        // HH:mm
  hours:        number        // 小时，1位小数
  quality:      number        // 1-5
  wakeTimes:    number
  note:         string | null
  aiSuggestion: string | null
}

/** 睡眠趋势点（对应 SleepPointVo.java） */
export interface SleepPointVo {
  date:    string   // MM-dd
  hours:   number
  quality: number
}

// ── API 函数（统一使用 http 实例，携带 token + baseURL）────────────────────────

/** POST /v1/sleep/record — 保存睡眠记录（同日自动覆盖） */
export const saveSleepRecordApi = (dto: SleepRecordDto) =>
  http.post<ApiResponse<SleepHistoryVo>>('/v1/sleep/record', dto)

/** GET /v1/sleep/history — 睡眠历史记录 */
export const getSleepHistoryApi = () =>
  http.get<ApiResponse<SleepHistoryVo[]>>('/v1/sleep/history')

/** GET /v1/sleep/trend — 近7天睡眠趋势 */
export const getSleepTrendApi = () =>
  http.get<ApiResponse<SleepPointVo[]>>('/v1/sleep/trend')

/** POST /v1/sleep/ai-analysis — AI 睡眠分析 */
export const getSleepAiAnalysisApi = () =>
  http.post<ApiResponse<string>>('/v1/sleep/ai-analysis')