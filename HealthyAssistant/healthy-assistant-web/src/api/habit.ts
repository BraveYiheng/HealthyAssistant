import http from './http'
import type { ApiResponse } from './auth'

// ── 对应后端 HabitWithStatusVo ────────────────────────────────────────────
export interface HabitWithStatusVo {
  id:              number
  icon:            string
  name:            string
  doneToday:       boolean
  consecutiveDays: number
  rate30:          number
  targetDays:      number
}

// ── 对应后端 Habit 实体（用于预设列表，已删除但保留类型以防用到）────────────
export interface HabitVo {
  id:       number
  icon:     string
  name:     string
  category: string | null
}

// ── 对应后端 HabitProgressVo ──────────────────────────────────────────────
export interface HabitProgressVo {
  habitId:     number
  icon:        string
  name:        string
  targetDays:  number
  /** 从习惯创建日到今天的实际天数（最大 = targetDays），前端用于区分冲刺期/稳定期 */
  elapsedDays: number
  doneDays:    number
  /** 完成率 0~100，分母 = min(elapsedDays, targetDays) */
  rate:        number
}

// ── 对应后端 HabitTodayStatsVo ────────────────────────────────────────────
export interface HabitTodayStatsVo {
  totalCount:      number
  doneCount:       number
  rate:            number
  rate30:          number
  totalStreakDays: number
}

// ── 对应后端 HabitCheckInResultVo ─────────────────────────────────────────
export interface HabitCheckInResultVo {
  habitId:         number
  isDone:          boolean
  consecutiveDays: number
}

// ── 对应前端 heatmap 数组元素（来自 HeatmapCellVo）────────────────────────
export interface HeatmapCellVo {
  date:  string   // yyyy-MM-dd
  level: number   // 0-4
}

// ── 对应后端 HabitDto ────────────────────────────────────────────────────
export interface HabitCreateDto {
  icon?:       string
  name:        string
  category?:   string
  targetDays?: number
}

/** GET /v1/habit/list — 用户习惯列表（含今日状态 + 连续天数 + 完成率）*/
export function getHabitListApi() {
  return http.get<ApiResponse<HabitWithStatusVo[]>>('/v1/habit/list')
}

/** POST /v1/habit — 创建自定义习惯 */
export function createHabitApi(data: HabitCreateDto) {
  return http.post<ApiResponse<HabitVo>>('/v1/habit', data)
}

/** DELETE /v1/habit/{id} — 删除习惯（后端捕获业务异常返回 400 code） */
export function deleteHabitApi(id: number) {
  return http.delete<ApiResponse<null>>(`/v1/habit/${id}`)
}

/** POST /v1/habit/{id}/checkin — 打卡 / 取消打卡（幂等切换）*/
export function toggleCheckInApi(id: number) {
  return http.post<ApiResponse<HabitCheckInResultVo>>(`/v1/habit/${id}/checkin`)
}

/** GET /v1/habit/stats — 今日完成统计 + 近30天综合完成率 */
export function getHabitStatsApi() {
  return http.get<ApiResponse<HabitTodayStatsVo>>('/v1/habit/stats')
}

/** GET /v1/habit/progress — 各习惯近30天完成进度 */
export function getHabitProgressApi() {
  return http.get<ApiResponse<HabitProgressVo[]>>('/v1/habit/progress')
}

/** GET /v1/habit/heatmap — 近90天打卡热力图 */
export function getHabitHeatmapApi() {
  return http.get<ApiResponse<HeatmapCellVo[]>>('/v1/habit/heatmap')
}

/** PUT /v1/habit/reorder — 保存习惯排序（传入按新顺序排列的 ID 数组）*/
export function reorderHabitsApi(habitIds: number[]) {
  return http.put<ApiResponse<null>>('/v1/habit/reorder', habitIds)
}

/** POST /v1/habit/reset — 重置习惯（清除当前习惯，按 sys_config 上限重新导入预设）*/
export function resetHabitsApi() {
  return http.post<ApiResponse<number>>('/v1/habit/reset')
}