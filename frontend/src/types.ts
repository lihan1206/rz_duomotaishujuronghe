export type ApiResponse<T> = {
  code: number
  message: string
  data: T
}

export type LoginResponse = {
  token: string
  username: string
  nickname: string
  role: string
  avatarText: string
}

export type CurrentUser = LoginResponse

export type PageResult<T> = {
  list: T[]
  total: number
  page: number
  size: number
}

export type RecordView = {
  id: number
  dataType: string
  sourceName: string
  fileName?: string | null
  fileUrl?: string | null
  textContent?: string | null
  sensorTemperature?: number | null
  sensorHumidity?: number | null
  sensorLight?: number | null
  fusionSummary: string
  riskLevel: string
  status: string
  createdBy?: string | null
  createdAt: string
}

export type AlertView = {
  id: number
  recordId: number
  alertLevel: string
  message: string
  handled: boolean
  handledAt?: string | null
  createdAt: string
}

export type UserView = {
  id: number
  username: string
  nickname: string
  role: string
  enabled: boolean
}

export type AuditView = {
  id: number
  username: string
  actionType: string
  targetType: string
  targetId?: string | null
  detail: string
  createdAt: string
}

export type DashboardSummary = {
  totalRecords: number
  todayRecords: number
  unhandledAlerts: number
  riskCount: Record<string, number>
  trend: { date: string; value: number }[]
  latestRecords: { id: number; sourceName: string; riskLevel: string; fusionSummary: string; createdAt: string }[]
  latestAlerts: { id: number; alertLevel: string; message: string; handled: boolean; createdAt: string }[]
  users: { id: number; username: string; nickname: string; role: string; enabled: boolean }[]
}
