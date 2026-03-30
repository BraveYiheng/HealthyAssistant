import http from './http'
import type { ApiResponse } from './auth'

// ── 对应后端 DashboardOverviewVo.Stats ──────────────────────────
export interface DashboardStats {
  weight: number
  targetWeight?: number
  sleepHours: number
  sleepQuality: number      // 1-5，0=无数据
  calories: number
  healthScore?: number      // null=未做过AI评估
}

// ── 对应后端 DashboardOverviewVo.WeightPoint ────────────────────
export interface WeightPoint {
  date: string              // "MM-dd"
  weight: number
  bmi: number
}

// ── 对应后端 DashboardOverviewVo.SleepPoint ─────────────────────
export interface SleepPoint {
  date: string              // "MM-dd"
  hours: number
  quality: number           // 1-5，0=无记录
}

// ── 对应后端 DashboardOverviewVo.ExercisePoint ──────────────────
export interface ExercisePoint {
  date: string              // "MM-dd"
  steps: number
  caloriesBurned: number    // 消耗热量 kcal
}

// ── 对应后端 DashboardOverviewVo.NutritionToday ─────────────────
export interface NutritionToday {
  proteinG: number
  carbG: number
  fatG: number
  calories: number
}

// ── 对应后端 DashboardOverviewVo.HeatmapCell ────────────────────
export interface HeatmapCell {
  date: string              // "yyyy-MM-dd"，供 tooltip 使用
  level: number             // 0-4
}

// ── 完整看板 VO ─────────────────────────────────────────────────
export interface DashboardOverview {
  stats: DashboardStats
  weightTrend: WeightPoint[]
  sleepTrend: SleepPoint[]
  exerciseTrend: ExercisePoint[]
  nutritionToday: NutritionToday
  heatmap: HeatmapCell[]
}

// ── API 调用 ────────────────────────────────────────────────────
export function getDashboardOverviewApi() {
  return http.get<ApiResponse<DashboardOverview>>('/v1/dashboard/overview')
}