import http from './http'
import type { ApiResponse } from './http'

export interface ChatSessionVo {
  sessionId:    number
  title:        string
  latestTime:   string
  messageCount: number
}

export interface ChatMessageVo {
  id:      number
  role:    'user' | 'assistant'
  content: string
  time:    string
}

export const getSessionsApi  = () =>
  http.get<ApiResponse<ChatSessionVo[]>>('/v1/chat/sessions')

export const newSessionApi   = () =>
  http.post<ApiResponse<{ sessionId: number }>>('/v1/chat/session')

export const deleteSessionApi = (sessionId: number) =>
  http.delete<ApiResponse<null>>(`/v1/chat/session/${sessionId}`)

export const getHistoryApi   = (sessionId: number) =>
  http.get<ApiResponse<ChatMessageVo[]>>(`/v1/chat/history/${sessionId}`)

export const sendMessageApi  = (sessionId: number, content: string) =>
  http.post<ApiResponse<ChatMessageVo>>('/v1/chat/send', { sessionId, content })