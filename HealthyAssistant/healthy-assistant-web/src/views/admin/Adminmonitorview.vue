<template>
    <div>
      <!-- ── 概览统计卡片 ── -->
      <div class="stat-grid" style="margin-bottom:16px;">
  
        <div class="stat-card">
          <div class="stat-icon">👥</div>
          <div class="stat-body">
            <div class="stat-val">{{ monitor?.totalUsers ?? '—' }}</div>
            <div class="stat-label">总用户数</div>
            <div class="stat-sub">
              正常 {{ monitor?.activeUsers ?? 0 }} ·
              禁用 <span :class="(monitor?.disabledUsers ?? 0) > 0 ? 'text-warn' : ''">{{ monitor?.disabledUsers ?? 0 }}</span>
            </div>
          </div>
        </div>
  
        <div class="stat-card">
          <div class="stat-icon">🆕</div>
          <div class="stat-body">
            <div class="stat-val">{{ monitor?.newUsersWeek ?? '—' }}</div>
            <div class="stat-label">本周新增用户</div>
            <div class="stat-sub">管理员 {{ monitor?.adminCount ?? 0 }} 人</div>
          </div>
        </div>
  
        <div class="stat-card">
          <div class="stat-icon">🔗</div>
          <div class="stat-body">
            <div class="stat-val">{{ monitor?.apiCallsToday ?? '—' }}</div>
            <div class="stat-label">今日 API 调用</div>
            <div class="stat-sub">平均响应 {{ monitor?.avgResponseMs ?? '—' }} ms</div>
          </div>
        </div>
  
        <div class="stat-card" :class="(monitor?.loginFailsToday ?? 0) >= 5 ? 'stat-warn' : ''">
          <div class="stat-icon">🚨</div>
          <div class="stat-body">
            <div class="stat-val" :class="(monitor?.loginFailsToday ?? 0) >= 5 ? 'text-danger' : ''">
              {{ monitor?.loginFailsToday ?? '—' }}
            </div>
            <div class="stat-label">今日异常登录</div>
            <div class="stat-sub">失败率 {{ monitor?.failRate ?? '—' }}</div>
          </div>
        </div>
  
      </div>
  
      <div class="grid-2col" style="margin-bottom:16px;">
  
        <!-- ── 日志类型分布 ── -->
        <div class="card">
          <div class="card-title">📊 近30天日志类型分布</div>
          <div v-if="!monitor" class="empty-tip">加载中…</div>
          <div v-else class="type-list">
            <div v-for="(count, type) in monitor.logTypeStats" :key="type" class="type-row">
              <span class="type-tag" :class="typeTagClass(String(type))">{{ typeCn(String(type)) }}</span>
              <div class="type-bar-wrap">
                <div class="type-bar"
                     :class="typeBarClass(String(type))"
                     :style="{ width: typeBarWidth(Number(count)) }"></div>
              </div>
              <span class="type-count">{{ count }}</span>
            </div>
            <div v-if="Object.keys(monitor.logTypeStats).length === 0" class="empty-tip">暂无日志数据</div>
          </div>
        </div>
  
        <!-- ── 日志类型筛选器 ── -->
        <div class="card">
          <div class="card-title" style="justify-content:space-between;">
            📋 日志筛选
            <div style="display:flex;gap:6px;">
              <select class="form-input log-select" v-model="logType" @change="loadLogs">
                <option value="">全部类型</option>
                <option value="login_fail">登录失败</option>
                <option value="api_call">API 调用</option>
                <option value="operation">操作记录</option>
              </select>
              <button class="btn btn-ghost btn-sm" @click="loadLogs" :disabled="logLoading">刷新</button>
              <button class="btn btn-ghost btn-sm" style="color:var(--accent);"
                      @click="clearToday" :disabled="logLoading">清除今日</button>
              <button class="btn btn-ghost btn-sm" style="color:#f87171;"
                      @click="clearAll" :disabled="logLoading">清除全部</button>
            </div>
          </div>
          <div v-if="logLoading" class="empty-tip">⏳ 加载中…</div>
          <div v-else-if="logs.length === 0" class="empty-tip">暂无日志</div>
          <div v-else class="log-list">
            <div v-for="l in logs" :key="l.id" class="log-row">
              <span class="log-badge" :class="typeTagClass(l.logType)">{{ typeCn(l.logType) }}</span>
              <div class="log-content">
                <span class="log-text">{{ l.content }}</span>
                <div class="log-meta">
                  <span v-if="l.userId">uid={{ l.userId }}</span>
                  <span v-if="l.ip">{{ l.ip }}</span>
                  <span v-if="l.uri">{{ l.uri }}</span>
                  <span v-if="l.costMs != null">{{ l.costMs }}ms</span>
                  <span>{{ fmtTime(l.createdAt) }}</span>
                </div>
              </div>
              <span class="log-status" :class="l.status === 1 ? 'ok' : 'fail'">
                {{ l.status === 1 ? '✓' : '✗' }}
              </span>
            </div>
          </div>
        </div>
  
      </div>
  
      <!-- Toast -->
      <div v-if="toast" class="toast" :class="toastType">{{ toast }}</div>
    </div>
  </template>
  
  <script setup lang="ts">
  import { ref, onMounted } from 'vue'
  import {
    getAdminMonitorApi, getAdminLogsApi,
    clearAllLogsApi, clearTodayLogsApi,
    type MonitorVo, type SysLog,
  } from '../../api/admin'
  
  const monitor   = ref<MonitorVo | null>(null)
  const logs      = ref<SysLog[]>([])
  const logType   = ref('')
  const logLoading = ref(false)
  const toast     = ref('')
  const toastType = ref<'success'|'error'>('success')
  
  const showToast = (msg: string, type: 'success'|'error' = 'error') => {
    toast.value = msg; toastType.value = type
    setTimeout(() => { toast.value = '' }, 3000)
  }
  
  const fmtTime = (t: string) => t ? t.replace('T', ' ').slice(0, 16) : '—'
  
  const typeCn = (type: string) => ({
    login_fail: '登录失败', api_call: 'API调用', operation: '操作记录',
  }[type] ?? type)
  
  const typeTagClass = (type: string) => ({
    login_fail: 'tag-danger', api_call: 'tag-ai', operation: 'tag-ok',
  }[type] ?? 'tag-default')
  
  const typeBarClass = (type: string) => ({
    login_fail: 'bar-danger', api_call: 'bar-ai', operation: 'bar-ok',
  }[type] ?? '')
  
  // 计算日志分布横条宽度（相对于最大值）
  const typeBarWidth = (count: number) => {
    if (!monitor.value) return '0%'
    const max = Math.max(...Object.values(monitor.value.logTypeStats).map(Number))
    return max > 0 ? (count / max * 100) + '%' : '0%'
  }
  
  const loadMonitor = async () => {
    try {
      monitor.value = (await getAdminMonitorApi()).data.data
    } catch {
      showToast('加载监控数据失败')
    }
  }
  
  const loadLogs = async () => {
    logLoading.value = true
    try {
      logs.value = (await getAdminLogsApi(logType.value || undefined, 80)).data.data ?? []
    } catch {
      showToast('加载日志失败')
    } finally {
      logLoading.value = false
    }
  }
  
  const clearToday = async () => {
    if (!confirm('确定清除今日所有日志？')) return
    try {
      await clearTodayLogsApi()
      showToast('今日日志已清除', 'success')
      loadLogs()
    } catch {
      showToast('清除失败')
    }
  }

  const clearAll = async () => {
    if (!confirm('确定清除全部日志？此操作不可恢复！')) return
    try {
      await clearAllLogsApi()
      showToast('全部日志已清除', 'success')
      loadLogs()
    } catch {
      showToast('清除失败')
    }
  }

  onMounted(() => Promise.all([loadMonitor(), loadLogs()]))
  </script>
  
  <style scoped>
  /* ── 概览卡 ── */
  .stat-grid {
    display: grid;
    grid-template-columns: repeat(auto-fill, minmax(200px, 1fr));
    gap: 14px;
  }
  .stat-card {
    background: var(--bg2, #181c24);
    border: 1px solid var(--border, rgba(255,255,255,.07));
    border-radius: 10px;
    padding: 16px;
    display: flex;
    align-items: flex-start;
    gap: 12px;
    transition: border-color .2s;
  }
  .stat-card:hover   { border-color: rgba(255,255,255,.12); }
  .stat-card.stat-warn { border-color: rgba(239,68,68,.3); background: rgba(239,68,68,.05); }
  .stat-icon { font-size: 22px; flex-shrink: 0; }
  .stat-body { flex: 1; }
  .stat-val   { font-size: 28px; font-weight: 700; color: var(--text1, #e8eaf0); line-height: 1.1; }
  .stat-label { font-size: 12px; color: var(--text2, #8b92a5); margin-top: 3px; }
  .stat-sub   { font-size: 11px; color: var(--text3, #5a6072); margin-top: 4px; }
  
  .text-warn   { color: #f59e0b; }
  .text-danger { color: #f87171; }
  
  /* ── 两列布局 ── */
  .grid-2col {
    display: grid;
    grid-template-columns: 1fr 1fr;
    gap: 14px;
  }
  @media (max-width: 900px) { .grid-2col { grid-template-columns: 1fr; } }
  
  /* ── 日志类型分布 ── */
  .type-list { display: flex; flex-direction: column; gap: 10px; margin-top: 8px; }
  .type-row  { display: flex; align-items: center; gap: 10px; }
  .type-bar-wrap { flex: 1; height: 6px; background: rgba(255,255,255,.06); border-radius: 4px; overflow: hidden; }
  .type-bar  { height: 100%; border-radius: 4px; transition: width .5s ease; }
  .bar-danger{ background: linear-gradient(90deg, #f87171, #ef4444); }
  .bar-ai    { background: linear-gradient(90deg, #818cf8, #6366f1); }
  .bar-ok    { background: linear-gradient(90deg, #00e5a0, #10b981); }
  .type-count{ font-size: 12px; color: var(--text2); width: 30px; text-align: right; }
  
  /* ── 日志列表 ── */
  .log-select {
    padding: 4px 8px; font-size: 12px; height: 28px; width: 110px;
    background: var(--bg2, #181c24);
    color: var(--text1, #e8eaf0);
    border: 1px solid var(--border, rgba(255,255,255,.1));
    border-radius: 6px;
    outline: none;
    cursor: pointer;
  }
  .log-select option {
    background: var(--bg2, #181c24);
    color: var(--text1, #e8eaf0);
  }
  .log-list { display: flex; flex-direction: column; gap: 6px; margin-top: 8px; max-height: 360px; overflow-y: auto; }
  .log-row  {
    display: flex; align-items: flex-start; gap: 8px;
    padding: 8px 10px; border-radius: 7px;
    background: rgba(0,0,0,.15);
    font-size: 11.5px;
  }
  .log-badge { flex-shrink: 0; font-size: 10px; padding: 2px 7px; border-radius: 12px; margin-top: 1px; }
  .log-content { flex: 1; min-width: 0; }
  .log-text { display: block; color: var(--text2); word-break: break-all; line-height: 1.4; }
  .log-meta {
    display: flex; gap: 8px; margin-top: 3px;
    color: var(--text3); font-size: 10.5px; flex-wrap: wrap;
  }
  .log-status { font-size: 13px; font-weight: 700; flex-shrink: 0; }
  .log-status.ok   { color: #00e5a0; }
  .log-status.fail { color: #f87171; }
  
  /* 通用标签 */
  .tag-danger  { background: rgba(239,68,68,.12); color: #f87171; }
  .tag-ai      { background: rgba(99,102,241,.12); color: #818cf8; }
  .tag-ok      { background: rgba(0,229,160,.12); color: #00e5a0; }
  .tag-default { background: rgba(255,255,255,.06); color: var(--text3); }
  
  .empty-tip { font-size: 12.5px; color: var(--text3); text-align: center; padding: 20px 0; }
  .btn-sm    { padding: 4px 10px; font-size: 11.5px; height: 28px; }
  
  /* Toast */
  .toast {
    position: fixed; bottom: 28px; left: 50%; transform: translateX(-50%);
    padding: 10px 24px; border-radius: 8px; font-size: 13px;
    z-index: 9999; animation: fadeUp .25s ease;
  }
  .toast.success { background: rgba(0,229,160,.18); color: #00e5a0; border: 1px solid rgba(0,229,160,.3); }
  .toast.error   { background: rgba(239,68,68,.18); color: #f87171; border: 1px solid rgba(239,68,68,.3); }
  @keyframes fadeUp {
    from { opacity: 0; transform: translateX(-50%) translateY(8px); }
    to   { opacity: 1; transform: translateX(-50%) translateY(0); }
  }
  </style>