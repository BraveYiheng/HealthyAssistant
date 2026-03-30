<template>
  <div>
    <div class="grid-2" style="margin-bottom:16px;align-items:stretch;">

      <!-- ── 添加运动记录 ── -->
      <div class="card" style="height:100%;box-sizing:border-box;">
        <div class="card-title">🏃 添加运动记录</div>
        <div class="grid-2">

          <div class="form-group">
            <label class="form-label">运动名称</label>
            <input class="form-input" type="text" v-model="form.exerciseName"
                   placeholder="如：清晨快走、力量训练">
          </div>

          <!-- 自定义运动类型下拉 -->
          <div class="form-group">
            <label class="form-label">运动类型</label>
            <div class="custom-select">
              <div class="custom-select-value" @click="typeOpen = !typeOpen">
                <span>{{ typeOptions.find(o => o.value === form.exerciseType)?.label }}</span>
                <span class="select-arrow" :class="{ open: typeOpen }">▾</span>
              </div>
              <div v-if="typeOpen" class="custom-select-menu">
                <div v-for="opt in typeOptions" :key="opt.value"
                     class="custom-select-item"
                     :class="{ active: form.exerciseType === opt.value }"
                     @click="form.exerciseType = opt.value; typeOpen = false; triggerCalcCalories()">
                  {{ opt.label }}
                </div>
              </div>
            </div>
          </div>

          <div class="form-group">
            <label class="form-label">时长（分钟）</label>
            <input class="form-input" type="number" v-model.number="form.durationMin"
                   min="1" placeholder="30" @input="triggerCalcCalories">
          </div>

          <!-- 自定义强度下拉 -->
          <div class="form-group">
            <label class="form-label">运动强度</label>
            <div class="custom-select">
              <div class="custom-select-value" @click="intensityOpen = !intensityOpen">
                <span>{{ intensityOptions.find(o => o.value === form.intensity)?.label }}</span>
                <span class="select-arrow" :class="{ open: intensityOpen }">▾</span>
              </div>
              <div v-if="intensityOpen" class="custom-select-menu">
                <div v-for="opt in intensityOptions" :key="opt.value"
                     class="custom-select-item"
                     :class="{ active: form.intensity === opt.value }"
                     @click="form.intensity = opt.value; intensityOpen = false; triggerCalcCalories()">
                  {{ opt.label }}
                </div>
              </div>
            </div>
          </div>

          <div class="form-group">
            <label class="form-label">步数（可选）</label>
            <input class="form-input" type="number" v-model.number="form.steps"
                   min="0" placeholder="8000">
          </div>

          <div class="form-group">
            <label class="form-label">
              消耗热量 (kcal)
              <span style="font-size:10px;color:var(--text3);margin-left:4px;">
                AI 实时估算（可手动修改）
              </span>
            </label>

            <!-- 计算中状态 -->
            <div v-if="calCalcLoading" class="cal-preview">
              <span style="color:var(--text3);font-size:12px;">⏳ 计算中...</span>
            </div>

            <!-- 有估算值：显示可编辑输入框 -->
            <div v-else-if="aiCalories !== null" class="cal-editable-wrap">
              <input
                class="form-input cal-editable-input"
                type="number"
                min="0"
                v-model.number="manualCalories"
                @input="userEdited = true"
              />
              <span class="cal-unit">kcal</span>
              <!-- AI 原始估算提示 -->
              <span
                v-if="userEdited && manualCalories !== aiCalories"
                class="cal-ai-hint"
                title="恢复 AI 估算值"
                @click="manualCalories = aiCalories; userEdited = false"
              >
                🤖 {{ aiCalories }} ↩
              </span>
            </div>

            <!-- 尚未估算 -->
            <div v-else class="cal-preview">
              <span style="color:var(--text3);font-size:12px;">填写类型和时长后自动估算</span>
            </div>
          </div>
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

      <!-- ── 统计卡片 + AI 运动计划 ── -->
      <div style="display:flex;flex-direction:column;gap:14px;min-width:0;">
        <div class="stats-grid" style="grid-template-columns:1fr 1fr 1fr;">
          <div class="stat-card">
            <div class="stat-icon">⏱️</div>
            <div class="stat-value">{{ weekStats.totalDuration }}<span>min</span></div>
            <div class="stat-label">本周时长</div>
          </div>
          <div class="stat-card">
            <div class="stat-icon">🔥</div>
            <div class="stat-value">{{ weekStats.totalCalories }}<span>kcal</span></div>
            <div class="stat-label">本周消耗</div>
          </div>
          <div class="stat-card">
            <div class="stat-icon">🏅</div>
            <div class="stat-value">{{ weekStats.sessionCount }}<span>次</span></div>
            <div class="stat-label">本周次数</div>
          </div>
        </div>

        <div class="card" style="flex:1;display:flex;flex-direction:column;">
          <div class="card-title" style="justify-content:space-between;">
            ✨ AI 运动计划
            <button class="btn btn-ghost btn-sm" @click="genAiPlan" :disabled="aiLoading">
              {{ aiLoading ? '⏳ 生成中...' : '🔄 生成计划' }}
            </button>
          </div>
          <div v-if="aiLoading" style="font-size:12.5px;color:var(--text3);">
            ⏳ 正在生成个性化运动计划...
          </div>
          <div v-else
               style="font-size:12.5px;line-height:1.9;color:var(--text2);flex:1;"
               v-html="aiPlan">
          </div>
        </div>
      </div>
    </div>

    <!-- ── 记录表格 + 趋势图 ── -->
    <div class="grid-2">
      <div class="card">
        <div class="card-title">📋 近期运动记录</div>
        <div v-if="listLoading" style="font-size:12.5px;color:var(--text3);padding:12px 0;">
          ⏳ 加载中...
        </div>
        <div v-else-if="records.length === 0"
             style="font-size:12.5px;color:var(--text3);padding:12px 0;">
          暂无运动记录
        </div>
        <div v-else class="table-wrap">
          <table>
            <thead>
              <tr>
                <th>日期</th><th>项目</th><th>时长</th>
                <th>消耗</th><th>强度</th><th>操作</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="r in records" :key="r.id">
                <td>{{ r.date }}</td>
                <td>{{ r.name }}</td>
                <td>{{ r.duration }}min</td>
                <td>{{ r.calories ?? '–' }} kcal</td>
                <td>
                  <span class="badge" :class="intensityBadge(r.intensity)">
                    {{ intensityLabel(r.intensity) }}
                  </span>
                </td>
                <td>
                  <span class="del-btn" @click="removeRecord(r.id)" title="删除">✕</span>
                </td>
              </tr>
            </tbody>
          </table>
        </div>
      </div>

      <div class="card">
        <div class="card-title">📊 近7天运动消耗趋势</div>
        <div ref="chartBar" style="width:100%;height:240px;"></div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, nextTick } from 'vue'
import {
  getExerciseListApi,
  addExerciseRecordApi,
  deleteExerciseRecordApi,
  getExerciseWeekStatsApi,
  getExerciseTrendApi,
  getExerciseAiPlanApi,
  calcExerciseCaloriesApi,
  type ExerciseRecordVo,
  type ExerciseWeekStatsVo,
  type ExercisePointVo,
} from '../api/exercise'

// ── 下拉选项配置 ──────────────────────────────────────────────────────────
const typeOptions = [
  { value: 'walking', label: '🚶 快走' },
  { value: 'running', label: '🏃 跑步' },
  { value: 'cycling', label: '🚴 骑行' },
  { value: 'gym',     label: '💪 健身' },
  { value: 'yoga',    label: '🧘 瑜伽' },
  { value: 'other',   label: '⚡ 其他' },
]
const intensityOptions = [
  { value: 'low',      label: '🟢 低强度' },
  { value: 'moderate', label: '🟡 中强度' },
  { value: 'high',     label: '🔴 高强度' },
]
const MET: Record<string, number> = {
  walking: 3.5, running: 8, cycling: 6, gym: 5, yoga: 2.5, other: 4
}

// ── 页面状态 ──────────────────────────────────────────────────────────────
const listLoading = ref(false)
const saving      = ref(false)
const aiLoading     = ref(false)
const calCalcLoading  = ref(false)
const aiCalories      = ref<number | null>(null)
const manualCalories  = ref<number | null>(null)   // 用户手动覆盖值
const userEdited      = ref(false)                  // 是否已手动修改
const saveError       = ref('')
const typeOpen      = ref(false)
const intensityOpen = ref(false)

const records   = ref<ExerciseRecordVo[]>([])
const weekStats = ref<ExerciseWeekStatsVo>({ totalDuration: 0, totalCalories: 0, sessionCount: 0 })
const aiPlan    = ref('<span style="color:var(--text3)">点击「AI 生成运动计划」获取个性化建议</span>')

// ── 表单 ──────────────────────────────────────────────────────────────────
const form = ref({
  exerciseName:   '',
  exerciseType:   'running',
  durationMin:    30,
  intensity:      'moderate',
  steps:          null as number | null,
  caloriesBurned: null as number | null,
})




// ── AI 估算消耗热量（类型/时长/强度变化时自动触发）─────────────────────────
let calTimer: ReturnType<typeof setTimeout> | null = null

const triggerCalcCalories = () => {
  if (!form.value.exerciseType || !form.value.durationMin) return
  if (calTimer) clearTimeout(calTimer)
  calTimer = setTimeout(doCalcCalories, 400)
}

const doCalcCalories = async () => {
  calCalcLoading.value = true
  try {
    const resp = await calcExerciseCaloriesApi({
      exerciseType: form.value.exerciseType,
      exerciseName: form.value.exerciseName || undefined,
      durationMin:  form.value.durationMin,
      intensity:    form.value.intensity,
    })
    aiCalories.value = resp.data?.data?.calories ?? null
    // 若用户未手动编辑，则同步到 manualCalories
    if (!userEdited.value) {
      manualCalories.value = aiCalories.value
    }
  } catch (e) {
    console.error('[ExerciseView] 热量估算失败:', e)
    // 降级到本地 MET 估算
    const met: Record<string, number> = { walking: 3.5, running: 8, cycling: 6, gym: 5, yoga: 2.5, other: 4 }
    const factor = { low: 0.8, moderate: 1.0, high: 1.2 }[form.value.intensity] ?? 1.0
    aiCalories.value = Math.round(met[form.value.exerciseType] ?? 4 * factor * 70 * (form.value.durationMin / 60))
    if (!userEdited.value) {
      manualCalories.value = aiCalories.value
    }
  } finally {
    calCalcLoading.value = false
  }
}

// ── 辅助函数 ──────────────────────────────────────────────────────────────
const intensityLabel = (v: string) => ({ low: '低', moderate: '中', high: '高' }[v] ?? v)
const intensityBadge = (v: string) => ({
  low: 'badge-green', moderate: 'badge-orange', high: 'badge-red'
}[v] ?? 'badge-green')

// ── 加载记录列表 ──────────────────────────────────────────────────────────
const loadRecords = async () => {
  listLoading.value = true
  try {
    const resp = await getExerciseListApi()
    records.value = resp.data?.data ?? []
  } catch (e) {
    console.error('[ExerciseView] 加载记录失败:', e)
  } finally {
    listLoading.value = false
  }
}

// ── 加载本周统计 ──────────────────────────────────────────────────────────
const loadWeekStats = async () => {
  try {
    const resp = await getExerciseWeekStatsApi()
    const s = resp.data?.data
    if (s) weekStats.value = {
      totalDuration: s.totalDuration ?? 0,
      totalCalories: Number(s.totalCalories) ?? 0,
      sessionCount:  s.sessionCount ?? 0,
    }
  } catch (e) {
    console.error('[ExerciseView] 加载周统计失败:', e)
  }
}

// ── 保存运动记录 ──────────────────────────────────────────────────────────
const saveRecord = async () => {
  saveError.value = ''
  if (!form.value.exerciseType) { saveError.value = '请选择运动类型'; return }
  if (!form.value.durationMin || form.value.durationMin <= 0) {
    saveError.value = '请输入有效时长'; return
  }

  saving.value = true
  try {
    await addExerciseRecordApi({
      exerciseName:   form.value.exerciseName.trim() || undefined,
      exerciseType:   form.value.exerciseType,
      durationMin:    form.value.durationMin,
      intensity:      form.value.intensity,
      steps:          form.value.steps || undefined,
      caloriesBurned: manualCalories.value || undefined,
    })
    // 重置表单
    form.value = {
      exerciseName: '', exerciseType: 'running', durationMin: 30,
      intensity: 'moderate', steps: null, caloriesBurned: null
    }
    aiCalories.value    = null
    manualCalories.value = null
    userEdited.value    = false
    // 刷新列表和统计
    await Promise.all([loadRecords(), loadWeekStats()])
    await initTrendChart()
  } catch (e: any) {
    saveError.value = e?.response?.data?.message || '保存失败，请重试'
    console.error('[ExerciseView] 保存失败:', e)
  } finally {
    saving.value = false
  }
}

// ── 删除运动记录 ──────────────────────────────────────────────────────────
const removeRecord = async (id: number) => {
  try {
    await deleteExerciseRecordApi(id)
    await Promise.all([loadRecords(), loadWeekStats()])
    await initTrendChart()
  } catch (e) {
    console.error('[ExerciseView] 删除失败:', e)
  }
}

// ── AI 运动计划 ───────────────────────────────────────────────────────────
const genAiPlan = async () => {
  aiLoading.value = true
  try {
    const resp = await getExerciseAiPlanApi()
    const plan = resp.data?.data
    aiPlan.value = plan?.trim()
      ? plan
      : '<span style="color:var(--text3)">暂无建议，请先记录运动数据。</span>'
  } catch (e: any) {
    const isTimeout = e?.code === 'ECONNABORTED' || String(e?.message).includes('timeout')
    aiPlan.value = isTimeout
      ? '<span style="color:var(--warn)">AI 响应超时，请稍后重试。</span>'
      : '<span style="color:var(--warn)">AI 计划获取失败，请稍后重试。</span>'
    console.error('[ExerciseView] AI计划失败:', e)
  } finally {
    aiLoading.value = false
  }
}

// ── 趋势图 ────────────────────────────────────────────────────────────────
const chartBar = ref<HTMLElement>()
let barInstance: any = null

const initTrendChart = async () => {
  await nextTick()
  const ec = (window as any).echarts
  if (!ec || !chartBar.value) return
  if (!barInstance) barInstance = ec.init(chartBar.value)

  let trendData: ExercisePointVo[] = []
  try {
    const resp = await getExerciseTrendApi()
    trendData = resp.data?.data ?? []
  } catch (e) {
    console.error('[ExerciseView] 趋势图加载失败:', e)
  }

  const todayStr = new Date().toISOString().slice(5, 10).replace('-', '-')
  const days     = trendData.map(d => d.date === todayStr ? '今日' : d.date)
  const calData  = trendData.map(d => Number(d.caloriesBurned) || 0)

  barInstance.setOption({
    backgroundColor: 'transparent',
    grid: { left: 10, right: 10, top: 20, bottom: 20, containLabel: true },
    tooltip: {
      trigger: 'axis',
      backgroundColor: '#0d1828', borderColor: '#1e3048',
      textStyle: { color: '#f0f4f8', fontSize: 12 },
      formatter: (params: any[]) => {
        const bar = params[0]
        return `${bar.axisValue}<br/>消耗：<b style="color:#00e5a0">${bar.value} kcal</b>`
      }
    },
    xAxis: {
      type: 'category', data: days,
      axisLine:  { lineStyle: { color: '#4d6275' } },
      axisLabel: { color: '#4d6275', fontSize: 10 }
    },
    yAxis: {
      type: 'value',
      axisLabel: { color: '#4d6275', fontSize: 10 },
      splitLine:  { lineStyle: { color: 'rgba(255,255,255,0.04)' } }
    },
    series: [{
      type: 'bar', name: '消耗热量', data: calData, barWidth: 14,
      itemStyle: {
        color: {
          type: 'linear', x: 0, y: 0, x2: 0, y2: 1,
          colorStops: [
            { offset: 0, color: '#00e5a0' },
            { offset: 1, color: 'rgba(0,229,160,0.3)' }
          ]
        },
        borderRadius: [4, 4, 0, 0]
      }
    }]
  })
}

// ── 初始化 ────────────────────────────────────────────────────────────────
onMounted(async () => {
  await Promise.all([loadRecords(), loadWeekStats()])
  initTrendChart()
})
</script>

<style scoped>
/* ── 表格 ── */
.table-wrap { overflow-x: auto; }
.badge { display: inline-flex; align-items: center; padding: 3px 8px;
         border-radius: 20px; font-size: 10.5px; font-weight: 600; }
.badge-green  { background: rgba(0,229,160,.12);  color: var(--accent); }
.badge-orange { background: rgba(245,158,11,.12); color: var(--warn); }
.badge-red    { background: rgba(244,63,94,.12);  color: var(--danger); }
.del-btn      { font-size: 11px; color: var(--text3); cursor: pointer;
                padding: 2px 4px; border-radius: 4px; transition: color .2s; }
.del-btn:hover { color: var(--danger); }

/* ── 热量估算展示框 ── */
.cal-preview { display: flex; align-items: center; min-height: 40px;
               padding: 8px 14px; border-radius: 8px;
               border: 1px solid var(--border); background: var(--surface); }

/* ── 热量可编辑区域 ── */
.cal-editable-wrap {
  display: flex; align-items: center; gap: 6px;
}
.cal-editable-input {
  width: 110px;
  font-size: 17px;
  font-weight: 700;
  color: var(--accent);
  text-align: center;
  padding: 6px 10px;
  flex-shrink: 0;
}
.cal-unit {
  font-size: 12px;
  color: var(--text3);
  flex-shrink: 0;
}
.cal-ai-hint {
  font-size: 11px;
  color: var(--text3);
  cursor: pointer;
  padding: 3px 8px;
  border-radius: 6px;
  border: 1px solid var(--border);
  background: var(--surface);
  transition: color .2s, border-color .2s;
  white-space: nowrap;
}
.cal-ai-hint:hover {
  color: var(--accent);
  border-color: var(--accent);
}

/* ── 小按钮 ── */
.btn-sm { padding: 4px 12px; font-size: 11.5px; }

/* ── 自定义下拉（完全暗色，不用原生 select）── */
.custom-select        { position: relative; user-select: none; }
.custom-select-value  { display: flex; justify-content: space-between; align-items: center;
                        padding: 8px 12px; border-radius: 8px; cursor: pointer;
                        border: 1px solid var(--border);
                        background: var(--surface);
                        color: var(--text1); font-size: 13px;
                        transition: border-color .2s; }
.custom-select-value:hover { border-color: var(--accent); }
.select-arrow      { font-size: 11px; color: var(--text3); transition: transform .2s; }
.select-arrow.open { transform: rotate(180deg); }
.custom-select-menu  { position: absolute; top: calc(100% + 4px); left: 0; right: 0;
                       background: var(--bg2); border: 1px solid var(--border);
                       border-radius: 8px; overflow: hidden; z-index: 100;
                       box-shadow: 0 8px 24px rgba(0,0,0,.4); }
.custom-select-item  { padding: 9px 14px; font-size: 13px; color: var(--text2);
                       cursor: pointer; transition: background .15s; }
.custom-select-item:hover  { background: rgba(255,255,255,.05); color: var(--text1); }
.custom-select-item.active { color: var(--accent); background: rgba(0,229,160,.08); }
</style>