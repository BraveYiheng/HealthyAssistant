import http from './http'
import type { ApiResponse } from './auth'

// ── 对应后端 ExerciseRecordVo ──────────────────────────────────────────────
export interface ExerciseRecordVo {
  id:        number
  date:      string        // MM-dd
  name:      string
  type:      string        // walking / running / cycling / gym / yoga / other
  duration:  number        // 分钟
  calories:  number | null // kcal
  intensity: string        // low / moderate / high
  steps:     number | null
}

// ── 对应后端 ExerciseWeekStatsVo ──────────────────────────────────────────
export interface ExerciseWeekStatsVo {
  totalDuration: number
  totalCalories: number
  sessionCount:  number
}

// ── 对应后端 ExercisePointVo ──────────────────────────────────────────────
export interface ExercisePointVo {
  date:          string
  steps:         number
  caloriesBurned: number
}

// ── 对应后端 ExerciseRecordDto ────────────────────────────────────────────
export interface ExerciseRecordDto {
  exerciseName?:   string
  exerciseType:    string
  durationMin:     number
  intensity:       string
  steps?:          number | null
  caloriesBurned?: number | null
  note?:           string
}

/** GET /v1/exercise/list — 近期运动记录（最多20条，按日期倒序）*/
export function getExerciseListApi() {
  return http.get<ApiResponse<ExerciseRecordVo[]>>('/v1/exercise/list')
}

/** POST /v1/exercise/record — 新增运动记录 */
export function addExerciseRecordApi(data: ExerciseRecordDto) {
  return http.post<ApiResponse<ExerciseRecordVo>>('/v1/exercise/record', data)
}

/** DELETE /v1/exercise/record/{id} — 删除运动记录 */
export function deleteExerciseRecordApi(id: number) {
  return http.delete<ApiResponse<null>>(`/v1/exercise/record/${id}`)
}

/** GET /v1/exercise/week-stats — 本周运动统计 */
export function getExerciseWeekStatsApi() {
  return http.get<ApiResponse<ExerciseWeekStatsVo>>('/v1/exercise/week-stats')
}

/** GET /v1/exercise/trend — 近7天运动消耗趋势 */
export function getExerciseTrendApi() {
  return http.get<ApiResponse<ExercisePointVo[]>>('/v1/exercise/trend')
}

/** POST /v1/exercise/ai-plan — 生成 AI 运动计划（HTML 字符串）*/
export function getExerciseAiPlanApi() {
  return http.post<ApiResponse<string>>('/v1/exercise/ai-plan')
}

/** POST /v1/exercise/calc-calories — AI 估算运动消耗热量 */
export function calcExerciseCaloriesApi(data: {
  exerciseType: string
  exerciseName?: string
  durationMin:  number
  intensity:    string
}) {
  return http.post<ApiResponse<{ calories: number }>>('/v1/exercise/calc-calories', data)
}