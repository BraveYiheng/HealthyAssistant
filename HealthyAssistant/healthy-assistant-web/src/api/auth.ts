import http from './http'

export interface LoginRequest {
  username: string
  password: string
}

export interface RegisterRequest {
  username: string
  password: string
  confirmPassword?: string
  email?: string
  nickname?: string
}

/** 后端统一响应格式 */
export interface ApiResponse<T> {
  code: number
  message: string
  data: T
}

/** 后端登录返回的 data 结构 */
export interface LoginData {
  token: string
  userId: number
  email: string
  username: string
  nickname?: string
  role: number
}

export function loginApi(data: LoginRequest) {
  return http.post<ApiResponse<LoginData>>('/v1/users/login', data)
}

export function registerApi(data: Omit<RegisterRequest, 'confirmPassword'>) {
  return http.post<ApiResponse<boolean>>('/v1/users/register', data)
}

