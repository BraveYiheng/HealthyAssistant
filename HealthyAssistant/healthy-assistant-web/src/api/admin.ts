import http from './http'
import type { ApiResponse } from './auth'

// ── 类型定义 ──────────────────────────────────────────────────────────────────

export interface UserInfoVo {
  id:             number
  username:       string
  nickname:       string | null
  email:          string | null
  role:           number   // 0=普通用户 1=管理员
  status:         number   // 1=正常 0=禁用
  loginFailCount: number
  lastLoginAt:    string | null
  createdAt:      string
}

export interface SysConfig {
  id:          number
  configKey:   string
  configValue: string
  description: string | null
  updatedBy:   number | null
  updatedAt:   string | null
}

export interface SysLog {
  id:        number
  userId:    number | null
  logType:   string            // login_fail | api_call | operation
  content:   string
  ip:        string | null
  uri:       string | null
  costMs:    number | null
  status:    number            // 1=成功 0=失败
  createdAt: string
}

export interface MonitorVo {
  totalUsers:      number
  activeUsers:     number
  disabledUsers:   number
  adminCount:      number
  newUsersWeek:    number
  totalLogs:       number
  apiCallsToday:   number
  loginFailsToday: number
  failRate:        string
  avgResponseMs:   string
  logTypeStats:    Record<string, number>
}

// ── 用户管理 API ──────────────────────────────────────────────────────────────

/** 用户列表（可按关键字搜索） */
export function getAdminUsersApi(keyword?: string) {
  return http.get<ApiResponse<UserInfoVo[]>>('/v1/admin/users', {
    params: keyword ? { keyword } : {},
  })
}

/** 修改用户状态（0=禁用 1=启用） */
export function updateUserStatusApi(id: number, status: 0 | 1) {
  return http.put<ApiResponse<null>>(`/v1/admin/users/${id}/status`, { status })
}

/** 修改用户角色（0=普通 1=管理员） */
export function updateUserRoleApi(id: number, role: 0 | 1) {
  return http.put<ApiResponse<null>>(`/v1/admin/users/${id}/role`, { role })
}

/** 重置用户密码 */
export function resetUserPasswordApi(id: number, newPassword: string) {
  return http.put<ApiResponse<null>>(`/v1/admin/users/${id}/password`, { newPassword })
}

// ── 系统配置 API ──────────────────────────────────────────────────────────────

/** 获取所有配置项 */
export function getAdminConfigsApi() {
  return http.get<ApiResponse<SysConfig[]>>('/v1/admin/config')
}

/** 更新配置项 */
export function updateAdminConfigApi(key: string, configValue: string, description?: string) {
  return http.put<ApiResponse<null>>(`/v1/admin/config/${key}`, {
    configValue,
    ...(description !== undefined ? { description } : {}),
  })
}

// ── 数据监控 API ──────────────────────────────────────────────────────────────

/** 监控概览数据 */
export function getAdminMonitorApi() {
  return http.get<ApiResponse<MonitorVo>>('/v1/admin/monitor')
}

/** 系统日志列表（可按类型过滤） */
export function getAdminLogsApi(logType?: string, limit = 100) {
  return http.get<ApiResponse<SysLog[]>>('/v1/admin/logs', {
    params: {
      ...(logType ? { logType } : {}),
      limit,
    },
  })
}

/** 清除全部日志 */
export function clearAllLogsApi() {
  return http.delete<ApiResponse<null>>('/v1/admin/logs/all')
}

/** 清除当天日志 */
export function clearTodayLogsApi() {
  return http.delete<ApiResponse<null>>('/v1/admin/logs/today')
}