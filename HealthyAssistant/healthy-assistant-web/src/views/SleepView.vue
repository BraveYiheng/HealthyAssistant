<template>
  <div>
    <div class="grid-2" style="margin-bottom:16px;align-items:stretch;">

      <!-- ── 记录昨晚睡眠 ── -->
      <div class="card" style="height:100%;box-sizing:border-box;">
        <div class="card-title">😴 记录昨晚睡眠</div>
        <div class="grid-2">
          <div class="form-group">
            <label class="form-label">入睡时间</label>
            <input class="form-input" type="datetime-local" v-model="form.bedTime">
          </div>
          <div class="form-group">
            <label class="form-label">起床时间</label>
            <input class="form-input" type="datetime-local" v-model="form.wakeTime">
          </div>
        </div>

        <div class="form-group">
          <label class="form-label">睡眠质量（自评）</label>
          <div class="quality-select">
            <div
              v-for="q in qualityOpts"
              :key="q.val"
              class="q-dot"
              :class="{ active: form.quality === q.val }"
              :title="q.label"
              @click="form.quality = q.val"
            >{{ q.emoji }}</div>
          </div>
        </div>

        <div class="form-group">
          <label class="form-label">夜间醒来次数</label>
          <input class="form-input" type="number" v-model.number="form.awakenings" min="0">
        </div>
        <div class="form-group">
          <label class="form-label">备注</label>
          <input class="form-input" type="text" v-model="form.note" placeholder="如：睡前看手机、饮酒等">
        </div>

        <div v-if="saveError" style="color:var(--danger);font-size:12px;margin-bottom:8px;">
          {{ saveError }}
        </div>

        <div style="display:flex;gap:8px;">
          <button class="btn btn-primary" @click="saveRecord" :disabled="saving">
            {{ saving ? '保存中...' : '保存记录' }}
          </button>
        </div>
      </div>

      <!-- ── 统计 + AI 睡眠分析 ── -->
      <div style="display:flex;flex-direction:column;gap:14px;min-width:0;">
        <div class="stats-grid" style="grid-template-columns:1fr 1fr;">
          <div class="stat-card">
            <div class="stat-icon">⏰</div>
            <div class="stat-value">{{ sleepDuration }}<span>h</span></div>
            <div class="stat-label">本次睡眠时长</div>
          </div>
          <div class="stat-card">
            <div class="stat-icon">⭐</div>
            <div class="stat-value">{{ form.quality }}<span>/5</span></div>
            <div class="stat-label">质量评分</div>
          </div>
        </div>

        <!-- AI 睡眠分析卡片 -->
        <div class="card" style="flex:1;display:flex;flex-direction:column;">
          <div class="card-title" style="justify-content:space-between;">
            ✨ AI 睡眠分析
            <button class="btn btn-ghost btn-sm" @click="runAiAnalysis" :disabled="aiLoading">
              {{ aiLoading ? '⏳ 分析中...' : '🔄 重新分析' }}
            </button>
          </div>
          <div v-if="aiLoading" style="font-size:12.5px;color:var(--text3);">
            ⏳ AI 正在分析您的睡眠数据...
          </div>
          <div v-else
               style="font-size:12.5px;line-height:1.9;color:var(--text2);flex:1;"
               v-html="aiAnalysis">
          </div>
        </div>
      </div>
    </div>

    <!-- ── 近7天睡眠趋势 ── -->
    <div class="card" style="margin-bottom:16px;">
      <div class="card-title">📊 近7天睡眠趋势</div>
      <div ref="chartTrend" style="width:100%;height:280px;"></div>
    </div>

    <!-- ── 睡眠历史记录表 ── -->
    <div class="card">
      <div class="card-title">📋 睡眠记录历史</div>
      <div v-if="historyLoading" style="font-size:12.5px;color:var(--text3);padding:12px 0;">
        ⏳ 加载中...
      </div>
      <div v-else-if="history.length === 0"
           style="font-size:12.5px;color:var(--text3);padding:12px 0;">
        暂无睡眠记录
      </div>
      <div v-else class="table-wrap">
        <table>
          <thead>
            <tr>
              <th>日期</th><th>入睡</th><th>起床</th>
              <th>时长</th><th>质量</th><th>醒来</th><th>备注</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="r in history" :key="r.id">
              <td>{{ r.date }}</td>
              <td>{{ r.bedTime }}</td>
              <td>{{ r.wakeTime }}</td>
              <td>{{ r.hours }}h</td>
              <td>
                <span :style="{ color: qualityColor(r.quality) }">
                  {{ qualityEmoji(r.quality) }} {{ r.quality }}/5
                </span>
              </td>
              <td>{{ r.wakeTimes }}次</td>
              <td style="color:var(--text3);">{{ r.note || '—' }}</td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, nextTick } from 'vue'
import {
  saveSleepRecordApi,
  getSleepHistoryApi,
  getSleepTrendApi,
  getSleepAiAnalysisApi,
  type SleepHistoryVo,
  type SleepPointVo,
} from '../api/sleep'

// ── 默认表单值 ────────────────────────────────────────────────────────────────
const yesterday = new Date(Date.now() - 86400000)
const padTwo = (n: number) => String(n).padStart(2, '0')
const toDateTimeLocal = (d: Date) =>
  `${d.getFullYear()}-${padTwo(d.getMonth() + 1)}-${padTwo(d.getDate())}T${padTwo(d.getHours())}:${padTwo(d.getMinutes())}`

const defaultBedTime = (() => {
  const d = new Date(yesterday); d.setHours(23, 15, 0, 0); return toDateTimeLocal(d)
})()
const defaultWakeTime = (() => {
  const d = new Date(); d.setHours(7, 30, 0, 0); return toDateTimeLocal(d)
})()

// ── 表单 ──────────────────────────────────────────────────────────────────────
const form = ref({
  bedTime:    defaultBedTime,
  wakeTime:   defaultWakeTime,
  quality:    4,
  awakenings: 0,
  note:       '',
})

const qualityOpts = [
  { val: 1, emoji: '😫', label: '很差' },
  { val: 2, emoji: '😞', label: '差'   },
  { val: 3, emoji: '😐', label: '一般' },
  { val: 4, emoji: '😊', label: '良好' },
  { val: 5, emoji: '😄', label: '很好' },
]

const sleepDuration = computed(() => {
  const diff = new Date(form.value.wakeTime).getTime() - new Date(form.value.bedTime).getTime()
  return diff > 0 ? (diff / 3600000).toFixed(1) : '—'
})

// ── 页面状态 ──────────────────────────────────────────────────────────────────
const saving         = ref(false)
const saveError      = ref('')
const historyLoading = ref(true)
const aiLoading      = ref(false)
const aiAnalysis     = ref('<span style="color:var(--text3)">点击「重新分析」获取 AI 个性化睡眠建议</span>')

const history    = ref<SleepHistoryVo[]>([])
const chartTrend = ref<HTMLElement>()
let   chartInstance: any = null

// ── 辅助函数 ──────────────────────────────────────────────────────────────────
const qualityColor = (q: number) =>
  (['', '#f43f5e', '#f59e0b', '#94aabe', '#00e5a0', '#00b8ff'] as const)[q] ?? '#94aabe'
const qualityEmoji = (q: number) =>
  (['', '😫', '😞', '😐', '😊', '😄'] as const)[q] ?? '😐'

// ── 加载历史记录 ──────────────────────────────────────────────────────────────
const loadHistory = async () => {
  historyLoading.value = true
  try {
    const resp = await getSleepHistoryApi()
    // 拦截器返回完整 AxiosResponse，resp.data = ApiResponse，resp.data.data = 业务数组
    history.value = resp.data.data ?? []
    const latest = history.value[0]
    if (latest?.aiSuggestion) {
      aiAnalysis.value = latest.aiSuggestion
    }
  } catch (e) {
    console.error('[SleepView] 加载历史失败:', e)
    history.value = []
  } finally {
    historyLoading.value = false
  }
}

// ── 保存记录 ──────────────────────────────────────────────────────────────────
const saveRecord = async () => {
  saveError.value = ''
  if (!form.value.bedTime || !form.value.wakeTime) {
    saveError.value = '请填写入睡时间和起床时间'; return
  }
  if (new Date(form.value.wakeTime) <= new Date(form.value.bedTime)) {
    saveError.value = '起床时间必须晚于入睡时间'; return
  }

  saving.value = true
  try {
    const resp = await saveSleepRecordApi({
      bedTime:    form.value.bedTime,
      wakeTime:   form.value.wakeTime,
      quality:    form.value.quality,
      awakenings: form.value.awakenings,
      note:       form.value.note || undefined,
    })
    await loadHistory()
    await initTrendChart()
    const vo = resp.data.data
    if (vo?.aiSuggestion) aiAnalysis.value = vo.aiSuggestion
  } catch (e: any) {
    saveError.value = e?.response?.data?.message || '保存失败，请重试'
    console.error('[SleepView] 保存失败:', e)
  } finally {
    saving.value = false
  }
}

// ── AI 睡眠分析 ───────────────────────────────────────────────────────────────
const runAiAnalysis = async () => {
  aiLoading.value = true
  try {
    const resp = await getSleepAiAnalysisApi()
    const result = resp.data.data
    aiAnalysis.value = result?.trim()
      ? result
      : '<span style="color:var(--text3)">暂无数据，请先记录睡眠。</span>'
  } catch (e: any) {
    const isTimeout = e?.code === 'ECONNABORTED' || String(e?.message).includes('timeout')
    aiAnalysis.value = isTimeout
      ? '<span style="color:var(--warn)">AI 响应超时，请稍后重试。</span>'
      : '<span style="color:var(--warn)">AI 分析获取失败，请稍后重试。</span>'
    console.error('[SleepView] AI分析失败:', e)
  } finally {
    aiLoading.value = false
  }
}

// ── 趋势图 ────────────────────────────────────────────────────────────────────
const initTrendChart = async () => {
  await nextTick()
  const ec = (window as any).echarts
  if (!ec) return

  await new Promise<void>(resolve => {
    requestAnimationFrame(() => requestAnimationFrame(() => resolve()))
  })

  if (!chartTrend.value) return
  chartInstance = ec.getInstanceByDom(chartTrend.value) ?? ec.init(chartTrend.value)

  let trendData: SleepPointVo[] = []
  try {
    const resp = await getSleepTrendApi()
    trendData = resp.data.data ?? []
  } catch (e) {
    console.error('[SleepView] 趋势图加载失败:', e)
  }

  const todayMMDD = `${padTwo(new Date().getMonth() + 1)}-${padTwo(new Date().getDate())}`
  const days      = trendData.map(d => d.date === todayMMDD ? '今日' : d.date)
  const hoursData = trendData.map(d => d.hours   ?? 0)
  const qualData  = trendData.map(d => d.quality === 0 ? null : (d.quality ?? null))

  chartInstance.setOption({
    backgroundColor: 'transparent',
    grid: { left: 10, right: 10, top: 30, bottom: 20, containLabel: true },
    tooltip: {
      trigger: 'axis',
      backgroundColor: '#0d1828', borderColor: '#1e3048',
      textStyle: { color: '#f0f4f8', fontSize: 12 },
      formatter: (params: any[]) => {
        const bar  = params.find((p: any) => p.seriesName === '睡眠时长')
        const line = params.find((p: any) => p.seriesName === '质量评分')
        return `${params[0].axisValue}<br/>
          睡眠时长：<b style="color:#7c6af5">${bar?.value ?? 0}h</b><br/>
          质量评分：<b style="color:#00e5a0">${line?.value ?? '—'}/5</b>`
      },
    },
    legend: {
      data: ['睡眠时长', '质量评分'],
      textStyle: { color: '#4d6275', fontSize: 10 },
      top: 0,
    },
    xAxis: {
      type: 'category', data: days,
      axisLine:  { lineStyle: { color: '#4d6275' } },
      axisLabel: { color: '#4d6275', fontSize: 10 },
    },
    yAxis: [
      {
        type: 'value', name: '小时', min: 0, max: 12,
        axisLabel: { color: '#4d6275', fontSize: 10 },
        splitLine: { lineStyle: { color: 'rgba(255,255,255,0.04)' } },
      },
      {
        type: 'value', name: '评分', min: 0, max: 5,
        axisLabel: { color: '#4d6275', fontSize: 10 },
        splitLine: { show: false },
      },
    ],
    series: [
      {
        name: '睡眠时长', type: 'bar', yAxisIndex: 0,
        data: hoursData, barWidth: 14,
        itemStyle: {
          color: {
            type: 'linear', x: 0, y: 0, x2: 0, y2: 1,
            colorStops: [
              { offset: 0, color: '#7c6af5' },
              { offset: 1, color: 'rgba(124,106,245,0.3)' },
            ],
          },
          borderRadius: [4, 4, 0, 0],
        },
      },
      {
        name: '质量评分', type: 'line', yAxisIndex: 1,
        data: qualData, smooth: true, symbol: 'circle', symbolSize: 6,
        connectNulls: false,
        lineStyle: { color: '#00e5a0', width: 2 },
        itemStyle:  { color: '#00e5a0' },
      },
    ],
  })
}

// ── 初始化 ────────────────────────────────────────────────────────────────────
onMounted(async () => {
  await loadHistory()
  await initTrendChart()
})
</script>

<style scoped>
.quality-select { display: flex; gap: 6px; margin-top: 6px; }
.q-dot {
  width: 32px; height: 32px; border-radius: 50%;
  display: flex; align-items: center; justify-content: center;
  cursor: pointer; font-size: 14px;
  background: var(--surface); border: 1px solid var(--border);
  transition: all .2s;
}
.q-dot.active { background: var(--accent); border-color: var(--accent); }
.table-wrap { overflow-x: auto; }
.btn-sm { padding: 4px 12px; font-size: 11.5px; }
</style>