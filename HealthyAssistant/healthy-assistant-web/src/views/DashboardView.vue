<template>
  <div>

    <!-- ══════════════════════════════════════════
         加载中状态
    ══════════════════════════════════════════ -->
    <div v-if="loading" class="dash-loading">
      <div class="dash-loading-spinner"></div>
      <span>数据加载中...</span>
    </div>

    <template v-else>

      <!-- ══════════════════════════════════════════
           Stats Row — 四张指标卡片
      ══════════════════════════════════════════ -->
      <div class="stats-grid">

        <!-- 体重 -->
        <div class="stat-card" style="--accent-color:var(--accent)">
          <div class="stat-icon">⚖️</div>
          <div class="stat-value">
            {{ stats.weight > 0 ? stats.weight.toFixed(1) : '—' }}<span>kg</span>
          </div>
          <div class="stat-label">当前体重</div>
          <div class="stat-change up" v-if="stats.targetWeight">
            目标 {{ stats.targetWeight }}kg
          </div>
          <div class="stat-change" v-else>健康评估</div>
        </div>

        <!-- 昨晚睡眠 -->
        <div class="stat-card" style="--accent-color:var(--accent3)">
          <div class="stat-icon">😴</div>
          <div class="stat-value">
            {{ stats.sleepHours > 0 ? stats.sleepHours.toFixed(1) : '—' }}<span>h</span>
          </div>
          <div class="stat-label">昨晚睡眠</div>
          <div class="stat-change" :class="sleepChangeClass">{{ sleepChangeText }}</div>
        </div>

        <!-- 今日摄入 -->
        <div class="stat-card" style="--accent-color:var(--warn)">
          <div class="stat-icon">🔥</div>
          <div class="stat-value">
            {{ stats.calories > 0 ? Math.round(stats.calories) : '—' }}<span>kcal</span>
          </div>
          <div class="stat-label">今日摄入</div>
          <div class="stat-change" :class="calorieChangeClass">{{ calorieChangeText }}</div>
        </div>

        <!-- 健康评分 -->
        <div class="stat-card" style="--accent-color:var(--accent2)">
          <div class="stat-icon">🏆</div>
          <div class="stat-value">
            {{ stats.healthScore != null ? stats.healthScore : '—' }}
            <span v-if="stats.healthScore != null">/100</span>
          </div>
          <div class="stat-label">健康评分</div>
          <div class="stat-change up" v-if="stats.healthScore != null">{{ scoreLabel }}</div>
          <div class="stat-change" v-else>前往健康评估获取</div>
        </div>

      </div>

      <!-- ══════════════════════════════════════════
           Charts Row 1：体重趋势 + 睡眠统计
      ══════════════════════════════════════════ -->
      <div class="grid-2" style="margin-bottom:16px;">
        <div class="card">
          <div class="card-title">📈 体重 / BMI 趋势（近30天）</div>
          <div ref="chartWeight" style="width:100%;height:240px;"></div>
        </div>
        <div class="card">
          <div class="card-title">🌙 睡眠统计（近7天）</div>
          <div ref="chartSleep" style="width:100%;height:240px;"></div>
        </div>
      </div>

      <!-- ══════════════════════════════════════════
           Charts Row 2：运动步数 + 热力图
      ══════════════════════════════════════════ -->
      <div class="grid-2" style="margin-bottom:16px;">
        <div class="card">
          <div class="card-title">🏃 运动消耗 · 步数（近7天）</div>
          <div ref="chartExercise" style="width:100%;height:240px;"></div>
        </div>
        <div class="card">
          <div class="card-title">🔥 习惯打卡热力图（近90天）</div>
          <div style="padding:6px 0 10px;">
            <div class="heatmap-grid">
              <div
                v-for="(cell, i) in heatmap"
                :key="i"
                class="heatmap-cell"
                :class="'l' + cell.level"
                :title="`${cell.date}`"
              ></div>
            </div>
            <div style="display:flex;align-items:center;gap:6px;margin-top:10px;font-size:10.5px;color:var(--text3);">
              <span>少</span>
              <div style="display:flex;gap:3px;">
                <div class="heatmap-cell"></div>
                <div class="heatmap-cell l1"></div>
                <div class="heatmap-cell l2"></div>
                <div class="heatmap-cell l3"></div>
                <div class="heatmap-cell l4"></div>
              </div>
              <span>多</span>
            </div>
          </div>
        </div>
      </div>

      <!-- ══════════════════════════════════════════
           Charts Row 3：营养分布 + 摄入进度
      ══════════════════════════════════════════ -->
      <div class="grid-2">
        <!-- 营养饼图 -->
        <div class="card">
          <div class="card-title">🥗 今日营养分布</div>
          <div style="display:flex;align-items:center;gap:16px;height:200px;">
            <div ref="chartNutrition" style="height:200px;flex:1;"></div>
            <div style="display:flex;flex-direction:column;gap:10px;min-width:110px;">
              <div>
                <div style="font-size:11px;color:var(--text3);">蛋白质</div>
                <div style="font-size:16px;font-weight:700;color:var(--accent)">
                  {{ nutrition.proteinG }}<small style="font-size:10px;font-weight:400;color:var(--text3)">g</small>
                </div>
              </div>
              <div>
                <div style="font-size:11px;color:var(--text3);">碳水</div>
                <div style="font-size:16px;font-weight:700;color:var(--accent2)">
                  {{ nutrition.carbG }}<small style="font-size:10px;font-weight:400;color:var(--text3)">g</small>
                </div>
              </div>
              <div>
                <div style="font-size:11px;color:var(--text3);">脂肪</div>
                <div style="font-size:16px;font-weight:700;color:var(--accent3)">
                  {{ nutrition.fatG }}<small style="font-size:10px;font-weight:400;color:var(--text3)">g</small>
                </div>
              </div>
              <div>
                <div style="font-size:11px;color:var(--text3);">总热量</div>
                <div style="font-size:16px;font-weight:700;color:var(--warn)">
                  {{ Math.round(Number(nutrition.calories)) }}<small style="font-size:10px;font-weight:400;color:var(--text3)">kcal</small>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- 今日摄入进度 -->
        <div class="card">
          <div class="card-title">📊 今日摄入进度</div>
          <div style="display:flex;flex-direction:column;gap:18px;padding:10px 4px;">
            <div>
              <div style="display:flex;justify-content:space-between;font-size:12px;margin-bottom:6px;">
                <span style="color:var(--text2)">🔥 热量</span>
                <span style="color:var(--warn)">{{ Math.round(Number(nutrition.calories)) }} / 1700 kcal</span>
              </div>
              <div class="progress-wrap">
                <div class="progress-bar" :style="{ width: pct(nutrition.calories, 1700) + '%', background:'var(--warn)' }"></div>
              </div>
            </div>
            <div>
              <div style="display:flex;justify-content:space-between;font-size:12px;margin-bottom:6px;">
                <span style="color:var(--text2)">💪 蛋白质</span>
                <span style="color:var(--accent)">{{ nutrition.proteinG }} / 100 g</span>
              </div>
              <div class="progress-wrap">
                <div class="progress-bar" :style="{ width: pct(nutrition.proteinG, 100) + '%', background:'var(--accent)' }"></div>
              </div>
            </div>
            <div>
              <div style="display:flex;justify-content:space-between;font-size:12px;margin-bottom:6px;">
                <span style="color:var(--text2)">🌾 碳水</span>
                <span style="color:var(--accent2)">{{ nutrition.carbG }} / 200 g</span>
              </div>
              <div class="progress-wrap">
                <div class="progress-bar" :style="{ width: pct(nutrition.carbG, 200) + '%', background:'var(--accent2)' }"></div>
              </div>
            </div>
            <div>
              <div style="display:flex;justify-content:space-between;font-size:12px;margin-bottom:6px;">
                <span style="color:var(--text2)">🥑 脂肪</span>
                <span style="color:var(--accent3)">{{ nutrition.fatG }} / 55 g</span>
              </div>
              <div class="progress-wrap">
                <div class="progress-bar" :style="{ width: pct(nutrition.fatG, 55) + '%', background:'var(--accent3)' }"></div>
              </div>
            </div>
          </div>
        </div>
      </div>

    </template>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, nextTick } from 'vue'
import { getDashboardOverviewApi } from '../api/dashboard'
import type {
  DashboardStats, WeightPoint, SleepPoint,
  ExercisePoint, NutritionToday, HeatmapCell,
} from '../api/dashboard'

// ── 状态 ──────────────────────────────────────────────────────
const loading = ref(true)

const stats = ref<DashboardStats>({
  weight: 0, sleepHours: 0, sleepQuality: 0, calories: 0,
})
const weightTrend   = ref<WeightPoint[]>([])
const sleepTrend    = ref<SleepPoint[]>([])
const exerciseTrend = ref<ExercisePoint[]>([])
const nutrition     = ref<NutritionToday>({ proteinG: 0, carbG: 0, fatG: 0, calories: 0 })
const heatmap       = ref<HeatmapCell[]>([])

// ── Chart DOM refs ─────────────────────────────────────────────
const chartWeight    = ref<HTMLElement>()
const chartSleep     = ref<HTMLElement>()
const chartExercise  = ref<HTMLElement>()
const chartNutrition = ref<HTMLElement>()

// ── Computed 显示文字 ──────────────────────────────────────────
const sleepChangeClass = computed(() => {
  const q = stats.value.sleepQuality ?? 0
  return q >= 4 ? 'up' : q <= 1 ? 'down' : ''
})
const sleepChangeText = computed(() => {
  const map: Record<number, string> = { 0:'暂无数据', 1:'很差 ↓', 2:'较差', 3:'一般', 4:'良好 ✓', 5:'优质 ✓' }
  return map[stats.value.sleepQuality ?? 0] ?? '—'
})

const calorieChangeClass = computed(() => {
  const c = stats.value.calories ?? 0
  return c > 0 ? (c <= 1700 ? 'up' : 'down') : ''
})
const calorieChangeText = computed(() => {
  const c = stats.value.calories ?? 0
  if (c === 0) return '今日暂无记录'
  const diff = Math.round(1700 - c)
  return diff >= 0 ? `距目标还差 ${diff} kcal` : `超出目标 ${Math.abs(diff)} kcal`
})

const scoreLabel = computed(() => {
  const s = stats.value.healthScore ?? 0
  return s >= 90 ? '🌟 非常健康' : s >= 80 ? '✅ 健康良好' : s >= 70 ? '📈 待改善' : '⚠️ 需关注'
})

// ── 工具函数 ───────────────────────────────────────────────────
const pct = (v: number | string | undefined, max: number) =>
  Math.min(100, Math.round(Number(v ?? 0) / max * 100))

// ── ECharts 配色 ───────────────────────────────────────────────
const C = {
  axis:  '#4d6275', grid: 'rgba(255,255,255,0.04)',
  g:     '#00e5a0', b: '#00b8ff', p: '#7c6af5', y: '#f59e0b', r: '#f43f5e',
}
const baseOpt = () => ({
  backgroundColor: 'transparent',
  grid: { left:10, right:14, top:28, bottom:20, containLabel:true },
  tooltip: {
    trigger:'axis', backgroundColor:'#0d1828',
    borderColor:'#1e3048', textStyle:{ color:'#f0f4f8', fontSize:12 },
  },
})
const axisLabel = (color = C.axis) => ({ color, fontSize: 10 })
const splitLine = () => ({ lineStyle: { color: C.grid } })
const axisLine  = () => ({ lineStyle: { color: C.axis } })

// ── 绘制所有图表 ───────────────────────────────────────────────
const drawCharts = () => {
  const ec = (window as any).echarts
  if (!ec) return

  const getOrInit = (el: HTMLElement | undefined) =>
    el ? (ec.getInstanceByDom(el) ?? ec.init(el)) : null

  // ① 体重 / BMI 趋势（近30天）
  const wInst = getOrInit(chartWeight.value)
  if (wInst) {
    const dates  = weightTrend.value.map(p => p.date)
    const wData  = weightTrend.value.map(p => Number(p.weight))
    const bData  = weightTrend.value.map(p => Number(p.bmi))
    const wMin   = wData.some(v => v > 0) ? Math.floor(Math.min(...wData.filter(v => v > 0))) - 2 : 50
    wInst.setOption({
      ...baseOpt(),
      legend: { data:['体重(kg)','BMI'], textStyle:{ color:C.axis, fontSize:10 }, top:4 },
      xAxis: { type:'category', data:dates, axisLine:axisLine(), axisLabel:{ ...axisLabel(), interval:4 } },
      yAxis: [
        { type:'value', name:'kg', min:wMin, axisLabel:axisLabel(), splitLine:splitLine() },
        { type:'value', name:'BMI', axisLabel:axisLabel(), splitLine:{ show:false } },
      ],
      series: [
        { name:'体重(kg)', type:'line', yAxisIndex:0, data:wData,
          smooth:true, symbol:'none',
          lineStyle:{ color:C.b, width:2 },
          itemStyle:{ color:C.b },
          areaStyle:{ color:{ type:'linear',x:0,y:0,x2:0,y2:1,
            colorStops:[{offset:0,color:'rgba(0,184,255,0.2)'},{offset:1,color:'rgba(0,184,255,0)'}] }} },
        { name:'BMI', type:'line', yAxisIndex:1, data:bData,
          smooth:true, symbol:'none',
          lineStyle:{ color:C.y, width:1.5, type:'dashed' },
          itemStyle:{ color:C.y } },
      ],
    })
  }

  // ② 睡眠统计（近7天）：时长柱 + 质量折线
  const sInst = getOrInit(chartSleep.value)
  if (sInst) {
    const dates   = sleepTrend.value.map(p => p.date)
    const hours   = sleepTrend.value.map(p => p.hours)
    const quality = sleepTrend.value.map(p => p.quality === 0 ? null : p.quality)
    sInst.setOption({
      ...baseOpt(),
      legend: { data:['时长(h)','质量(1-5)'], textStyle:{ color:C.axis, fontSize:10 }, top:4 },
      xAxis: { type:'category', data:dates, axisLine:axisLine(), axisLabel:axisLabel() },
      yAxis: [
        { type:'value', name:'小时', min:0, max:12, axisLabel:axisLabel(), splitLine:splitLine() },
        { type:'value', name:'质量', min:0, max:5,  axisLabel:axisLabel(), splitLine:{ show:false } },
      ],
      series: [
        { name:'时长(h)', type:'bar', yAxisIndex:0, data:hours, barWidth:14,
          itemStyle:{ color:{ type:'linear',x:0,y:0,x2:0,y2:1,
            colorStops:[{offset:0,color:C.p},{offset:1,color:'rgba(124,106,245,0.2)'}]},
            borderRadius:[4,4,0,0] }},
        { name:'质量(1-5)', type:'line', yAxisIndex:1, data:quality,
          smooth:true, symbol:'circle', symbolSize:5, connectNulls:false,
          lineStyle:{ color:C.y, width:2 }, itemStyle:{ color:C.y } },
      ],
    })
  }

  // ③ 运动（近7天）：消耗热量柱 + 步数折线
  const eInst = getOrInit(chartExercise.value)
  if (eInst) {
    const dates    = exerciseTrend.value.map(p => p.date)
    const calories = exerciseTrend.value.map(p => p.caloriesBurned)
    const steps    = exerciseTrend.value.map(p => p.steps)
    eInst.setOption({
      ...baseOpt(),
      legend: { data:['消耗热量(kcal)','步数'], textStyle:{ color:C.axis, fontSize:10 }, top:4 },
      xAxis: { type:'category', data:dates, axisLine:axisLine(), axisLabel:axisLabel() },
      yAxis: [
        { type:'value', name:'kcal', axisLabel:axisLabel(), splitLine:splitLine() },
        { type:'value', name:'步数', axisLabel:axisLabel(), splitLine:{ show:false } },
      ],
      series: [
        { name:'消耗热量(kcal)', type:'bar', yAxisIndex:0, data:calories, barWidth:14,
          itemStyle:{ color:{ type:'linear',x:0,y:0,x2:0,y2:1,
            colorStops:[{offset:0,color:C.b},{offset:1,color:'rgba(0,184,255,0.2)'}]},
            borderRadius:[4,4,0,0] }},
        { name:'步数', type:'line', yAxisIndex:1, data:steps,
          smooth:true, symbol:'circle', symbolSize:5,
          lineStyle:{ color:C.g, width:2 }, itemStyle:{ color:C.g } },
      ],
    })
  }

  // ④ 营养饼图（按热量 kcal 占比）
  const nInst = getOrInit(chartNutrition.value)
  if (nInst) {
    const nut = nutrition.value
    const p   = Number(nut.proteinG) * 4
    const c   = Number(nut.carbG)    * 4
    const f   = Number(nut.fatG)     * 9
    const hasData = p + c + f > 0
    nInst.setOption({
      backgroundColor: 'transparent',
      tooltip: { trigger:'item', backgroundColor:'#0d1828', borderColor:'#1e3048',
        textStyle:{ color:'#f0f4f8', fontSize:12 }, formatter:'{b}: {c} kcal ({d}%)' },
      series:[{
        type:'pie', radius:['50%','75%'], center:['50%','50%'],
        data: hasData
          ? [
              { value:Math.round(p), name:'蛋白质', itemStyle:{ color:C.g } },
              { value:Math.round(c), name:'碳水',   itemStyle:{ color:C.b } },
              { value:Math.round(f), name:'脂肪',   itemStyle:{ color:C.p } },
            ]
          : [{ value:1, name:'暂无今日数据', itemStyle:{ color:'rgba(255,255,255,0.06)' } }],
        label:{ show: !hasData, color:C.axis, fontSize:11 },
        emphasis:{ scale:true, scaleSize:8 },
      }],
    })
  }
}

// ── 拉取数据 & 渲染 ────────────────────────────────────────────
const fetchDashboard = async () => {
  loading.value = true
  try {
    const resp = await getDashboardOverviewApi()
    const data = resp.data?.data
    if (!data) return

    // Stats 卡片
    stats.value = {
      weight:       Number(data.stats?.weight      ?? 0),
      targetWeight: data.stats?.targetWeight != null ? Number(data.stats.targetWeight) : undefined,
      sleepHours:   Number(data.stats?.sleepHours  ?? 0),
      sleepQuality: data.stats?.sleepQuality ?? 0,
      calories:     Number(data.stats?.calories    ?? 0),
      healthScore:  data.stats?.healthScore  ?? undefined,
    }

    // 图表数据
    weightTrend.value   = data.weightTrend   ?? []
    sleepTrend.value    = data.sleepTrend    ?? []
    exerciseTrend.value = data.exerciseTrend ?? []
    heatmap.value       = data.heatmap       ?? []

    // 营养（后端字段已是数字，转一下保险）
    const nut = data.nutritionToday
    nutrition.value = {
      proteinG: Number(nut?.proteinG  ?? 0),
      carbG:    Number(nut?.carbG     ?? 0),
      fatG:     Number(nut?.fatG      ?? 0),
      calories: Number(nut?.calories  ?? 0),
    }

  } catch (e) {
    console.error('[Dashboard] 数据请求失败:', e)
  } finally {
    loading.value = false
    // nextTick 只保证 Vue patch，grid 重排需再等两帧
    await nextTick()
    requestAnimationFrame(() => {
      requestAnimationFrame(() => {
        drawCharts()
        initResizeObserver()
      })
    })
  }
}

// ResizeObserver 兜底：容器尺寸变化时强制 resize，保证各图表等宽
let _ro: ResizeObserver | null = null
function initResizeObserver() {
  const ec = (window as any).echarts
  if (!ec) return
  const chartEls = [
    chartWeight.value, chartSleep.value,
    chartExercise.value, chartNutrition.value,
  ].filter(Boolean) as HTMLElement[]

  _ro?.disconnect()
  _ro = new ResizeObserver(() => {
    chartEls.forEach(el => {
      ec.getInstanceByDom(el)?.resize()
    })
  })
  chartEls.forEach(el => {
    if (el.parentElement) _ro!.observe(el.parentElement)
  })
}

onMounted(fetchDashboard)
</script>

<style scoped>
/* 加载动画 */
.dash-loading {
  display: flex; align-items: center; justify-content: center; gap: 10px;
  height: 200px; color: var(--text3); font-size: 13px;
}
.dash-loading-spinner {
  width: 18px; height: 18px;
  border: 2px solid var(--border);
  border-top-color: var(--accent);
  border-radius: 50%;
  animation: spin .7s linear infinite;
}
@keyframes spin { to { transform: rotate(360deg); } }

/* 热力图 */
.heatmap-grid {
  display: flex; gap: 3px; flex-wrap: wrap;
}
.heatmap-cell {
  width: 11px; height: 11px; border-radius: 2px;
  background: var(--border); flex-shrink: 0;
  transition: opacity .15s;
}
.heatmap-cell.l0 { background: var(--border); }
.heatmap-cell.l1 { background: rgba(0,229,160,.18); }
.heatmap-cell.l2 { background: rgba(0,229,160,.42); }
.heatmap-cell.l3 { background: rgba(0,229,160,.70); }
.heatmap-cell.l4 { background: var(--accent); }
.heatmap-cell:hover { opacity: .75; }
</style>