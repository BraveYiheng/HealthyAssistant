<template>
  <div>
    <div class="grid-31" style="margin-bottom:16px;">

      <!-- ── 今日饮食记录 ── -->
      <div class="card">
        <div class="card-title" style="justify-content:space-between;">
          🍽️ 今日饮食记录（{{ todayDate }}）
          <button class="btn btn-primary btn-sm" @click="openAdd">+ 添加食物</button>
        </div>

        <div v-if="pageLoading" style="font-size:12.5px;color:var(--text3);padding:12px 0;">
          ⏳ 加载中...
        </div>

        <template v-else>
          <div v-for="meal in meals" :key="meal.type" class="meal-section">
            <div class="meal-head">{{ meal.icon }} {{ meal.label }}</div>
            <div v-for="food in meal.items" :key="food.id" class="food-row">
              <span class="food-name">{{ food.foodName }}</span>
              <span class="tag">{{ food.amount || '–' }}</span>
              <span class="food-cal">{{ food.calories ?? 0 }} kcal</span>
              <span class="del-btn" @click="removeFood(food.id)" title="删除">✕</span>
            </div>
            <div v-if="meal.items.length === 0"
                 style="font-size:12px;color:var(--text3);padding:4px 0;">
              暂无记录
            </div>
          </div>

          <!-- 营养汇总 -->
          <div style="border-top:1px solid var(--border);padding-top:12px;margin-top:6px;
                      display:flex;gap:16px;flex-wrap:wrap;">
            <div>
              <div style="font-size:10.5px;color:var(--text3);">总热量</div>
              <div style="font-size:15px;font-weight:700;color:var(--accent)">
                {{ totalCalories }} kcal
              </div>
            </div>
            <div>
              <div style="font-size:10.5px;color:var(--text3);">蛋白质</div>
              <div style="font-size:15px;font-weight:700;">{{ totalProtein }}g</div>
            </div>
            <div>
              <div style="font-size:10.5px;color:var(--text3);">碳水</div>
              <div style="font-size:15px;font-weight:700;">{{ totalCarb }}g</div>
            </div>
            <div>
              <div style="font-size:10.5px;color:var(--text3);">脂肪</div>
              <div style="font-size:15px;font-weight:700;">{{ totalFat }}g</div>
            </div>
          </div>
        </template>
      </div>

      <!-- ── 营养分析 + AI 建议 ── -->
      <div style="display:flex;flex-direction:column;gap:14px;">

        <div class="card">
          <div class="card-title">🥗 热量营养分析</div>
          <div ref="chartPie" style="width:100%;height:160px;"></div>
          <div style="margin-top:10px;">
            <div class="progress-wrap">
              <div class="progress-label">
                <span>热量进度</span><span>{{ totalCalories }} / 1,700 kcal</span>
              </div>
              <div class="progress-track">
                <div class="progress-fill" :style="{ width: calPct + '%' }"></div>
              </div>
            </div>
            <div class="progress-wrap">
              <div class="progress-label">
                <span>蛋白质</span><span>{{ totalProtein }} / 100g</span>
              </div>
              <div class="progress-track">
                <div class="progress-fill"
                     :style="{ width: Math.min(100, Number(totalProtein)) + '%',
                               background: 'linear-gradient(90deg,var(--accent2),var(--accent3))' }">
                </div>
              </div>
            </div>
          </div>
        </div>

        <div class="card">
          <div class="card-title">✨ AI 饮食建议</div>
          <div v-if="aiLoading" style="font-size:12.5px;color:var(--text3);">⏳ AI 分析中...</div>
          <div v-else style="font-size:12.5px;line-height:1.8;color:var(--text2);" v-html="aiAdvice"></div>
          <button class="btn btn-ghost btn-sm" style="margin-top:10px;"
                  @click="refreshAi" :disabled="aiLoading">
            🔄 重新生成建议
          </button>
        </div>
      </div>
    </div>

    <!-- ── 近7天趋势 ── -->
    <div class="card">
      <div class="card-title">📊 近7天热量摄入趋势</div>
      <div ref="chartTrend" style="width:100%;height:240px;"></div>
    </div>

    <!-- ── 添加食物弹窗 ── -->
    <div v-if="showAddFood" class="modal-mask" @click.self="closeAdd">
      <div class="modal-box">
        <div style="font-size:15px;font-weight:700;margin-bottom:16px;">➕ 添加食物</div>

        <!-- 餐次选择 — 自定义样式避免浏览器默认白底 -->
        <div class="form-group">
          <label class="form-label">餐次</label>
          <div class="custom-select">
            <div class="custom-select-value" @click="mealDropOpen = !mealDropOpen">
              <span>{{ mealOptions.find(m => m.value === newFood.mealType)?.label }}</span>
              <span class="select-arrow" :class="{ open: mealDropOpen }">▾</span>
            </div>
            <div v-if="mealDropOpen" class="custom-select-menu">
              <div
                v-for="opt in mealOptions"
                :key="opt.value"
                class="custom-select-item"
                :class="{ active: newFood.mealType === opt.value }"
                @click="newFood.mealType = opt.value; mealDropOpen = false"
              >
                {{ opt.label }}
              </div>
            </div>
          </div>
        </div>

        <!-- 食物名称 -->
        <div class="form-group">
          <label class="form-label">食物名称 <span style="color:var(--danger)">*</span></label>
          <input
            class="form-input"
            type="text"
            v-model="newFood.foodName"
            placeholder="如：鸡胸肉、糙米饭、苹果"
            @blur="triggerCalc"
          >
        </div>

        <!-- 食用量 -->
        <div class="form-group">
          <label class="form-label">食用量 <span style="color:var(--danger)">*</span></label>
          <input
            class="form-input"
            type="text"
            v-model="newFood.amount"
            placeholder="如：150g、1碗、2个"
            @blur="triggerCalc"
          >
        </div>

        <!-- AI 计算结果预览 -->
        <div class="nutrition-preview">
          <div v-if="calcLoading" class="preview-loading">
            <span>🤖 AI 计算营养中...</span>
          </div>
          <div v-else-if="nutrition" class="preview-grid">
            <div class="preview-item">
              <div class="preview-val" style="color:var(--accent)">{{ nutrition.calories }}</div>
              <div class="preview-key">热量 kcal</div>
            </div>
            <div class="preview-item">
              <div class="preview-val">{{ nutrition.proteinG }}</div>
              <div class="preview-key">蛋白质 g</div>
            </div>
            <div class="preview-item">
              <div class="preview-val">{{ nutrition.carbG }}</div>
              <div class="preview-key">碳水 g</div>
            </div>
            <div class="preview-item">
              <div class="preview-val">{{ nutrition.fatG }}</div>
              <div class="preview-key">脂肪 g</div>
            </div>
          </div>
          <div v-else class="preview-hint">
            填写食物名称和食用量后，AI 自动计算营养数据
          </div>
        </div>

        <div v-if="addError" style="color:var(--danger);font-size:12px;margin:8px 0;">
          {{ addError }}
        </div>

        <div style="display:flex;gap:8px;margin-top:12px;">
          <button class="btn btn-primary" @click="addFood" :disabled="adding || calcLoading">
            {{ adding ? '添加中...' : '添加' }}
          </button>
          <button class="btn btn-ghost" @click="closeAdd">取消</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, nextTick } from 'vue'
import {
  getDietTodayApi,
  addDietRecordApi,
  deleteDietRecordApi,
  calcNutritionApi,
  getDietTrendApi,
  getDietAiAdviceApi,
  type DietItemVo,
  type DietDayVo,
  type NutritionResult,
} from '../api/diet'

const todayDate = new Date().toISOString().slice(0, 10)

// ── 餐次配置 ──────────────────────────────────────────────────────────────
const mealOptions = [
  { value: 'breakfast', label: '🌅 早餐' },
  { value: 'lunch',     label: '☀️ 午餐' },
  { value: 'dinner',    label: '🌙 晚餐' },
  { value: 'snack',     label: '🍎 加餐' },
]
const MEAL_CONFIG = [
  { type: 'breakfast', icon: '🌅', label: '早餐' },
  { type: 'lunch',     icon: '☀️', label: '午餐' },
  { type: 'dinner',    icon: '🌙', label: '晚餐' },
  { type: 'snack',     icon: '🍎', label: '加餐' },
]

// ── 页面数据 ──────────────────────────────────────────────────────────────
const pageLoading   = ref(false)
const allRecords    = ref<DietItemVo[]>([])

interface MealGroup { type: string; icon: string; label: string; items: DietItemVo[] }
const meals = ref<MealGroup[]>(MEAL_CONFIG.map(c => ({ ...c, items: [] })))

const totalCalories = computed(() => allRecords.value.reduce((s, r) => s + (r.calories ?? 0), 0))
const totalProtein  = computed(() => +allRecords.value.reduce((s, r) => s + (r.proteinG ?? 0), 0).toFixed(1))
const totalCarb     = computed(() => +allRecords.value.reduce((s, r) => s + (r.carbG    ?? 0), 0).toFixed(1))
const totalFat      = computed(() => +allRecords.value.reduce((s, r) => s + (r.fatG     ?? 0), 0).toFixed(1))
const calPct        = computed(() => Math.min(100, Math.round((totalCalories.value / 1700) * 100)))

// ── 加载记录 ──────────────────────────────────────────────────────────────
const loadRecords = async () => {
  pageLoading.value = true
  try {
    const resp = await getDietTodayApi()
    const data = resp.data?.data
    if (!data) return

    // 从今日总览中拍平 meals map → 一个统一列表（用于营养汇总）
    const allItems: DietItemVo[] = Object.values(data.meals ?? {}).flat()
    allRecords.value = allItems
    meals.value = MEAL_CONFIG.map(c => ({
      ...c,
      items: data.meals?.[c.type] ?? []
    }))

    // 若后端 aiAdvice 有缓存，直接展示
    if (data.aiAdvice?.trim()) {
      aiAdvice.value = data.aiAdvice
    }

    updatePie()
  } catch (e) {
    console.error('[DietView] 加载失败:', e)
  } finally {
    pageLoading.value = false
  }
}

// ── 添加食物 ──────────────────────────────────────────────────────────────
const showAddFood  = ref(false)
const mealDropOpen = ref(false)
const adding       = ref(false)
const addError     = ref('')
const nutrition    = ref<NutritionResult | null>(null)
const calcLoading  = ref(false)
let   calcTimer:   ReturnType<typeof setTimeout> | null = null

const newFood = ref({ mealType: 'breakfast', foodName: '', amount: '' })

const openAdd = () => {
  showAddFood.value  = true
  mealDropOpen.value = false
  addError.value     = ''
  nutrition.value    = null
  newFood.value      = { mealType: 'breakfast', foodName: '', amount: '' }
}

const closeAdd = () => {
  showAddFood.value  = false
  mealDropOpen.value = false
  if (calcTimer) clearTimeout(calcTimer)
}

// 名称或用量 blur 后触发 AI 计算（防抖 300ms）
const triggerCalc = () => {
  if (!newFood.value.foodName.trim() || !newFood.value.amount.trim()) return
  if (calcTimer) clearTimeout(calcTimer)
  calcTimer = setTimeout(doCalc, 300)
}

const doCalc = async () => {
  calcLoading.value = true
  nutrition.value   = null
  try {
    const resp = await calcNutritionApi(newFood.value.foodName.trim(), newFood.value.amount.trim())
    nutrition.value = resp.data?.data ?? null
  } catch (e) {
    console.error('[DietView] 营养计算失败:', e)
  } finally {
    calcLoading.value = false
  }
}

const addFood = async () => {
  addError.value = ''
  if (!newFood.value.foodName.trim()) { addError.value = '请填写食物名称'; return }
  if (!newFood.value.amount.trim())   { addError.value = '请填写食用量';   return }

  adding.value = true
  try {
    await addDietRecordApi({
      mealType: newFood.value.mealType,
      foodName: newFood.value.foodName.trim(),
      amount:   newFood.value.amount.trim(),
    })
    closeAdd()
    await loadRecords()
  } catch (e: any) {
    addError.value = e?.response?.data?.message || '添加失败，请重试'
    console.error('[DietView] 添加失败:', e)
  } finally {
    adding.value = false
  }
}

// ── 删除食物 ──────────────────────────────────────────────────────────────
const removeFood = async (id: number) => {
  try {
    await deleteDietRecordApi(id)
    await loadRecords()
  } catch (e) {
    console.error('[DietView] 删除失败:', e)
  }
}

// ── AI 饮食建议 ───────────────────────────────────────────────────────────
const aiLoading = ref(false)
const aiAdvice  = ref('<span style="color:var(--text3)">加载中...</span>')

const refreshAi = async () => {
  aiLoading.value = true
  try {
    const resp  = await getDietAiAdviceApi()
    const advice = resp.data?.data
    aiAdvice.value = advice?.trim()
      ? advice
      : '<span style="color:var(--text3)">暂无建议，请先记录今日饮食。</span>'
  } catch (e: any) {
    const isTimeout = e?.code === 'ECONNABORTED' || String(e?.message).includes('timeout')
    aiAdvice.value = isTimeout
      ? '<span style="color:var(--warn)">AI 响应超时，请稍后重试。</span>'
      : '<span style="color:var(--warn)">AI 建议获取失败，请稍后重试。</span>'
  } finally {
    aiLoading.value = false
  }
}

// ── ECharts ───────────────────────────────────────────────────────────────
const chartPie   = ref<HTMLElement>()
const chartTrend = ref<HTMLElement>()
let pieInstance:   any = null
let trendInstance: any = null

const updatePie = async () => {
  await nextTick()
  const ec = (window as any).echarts
  if (!ec || !chartPie.value) return
  if (!pieInstance) pieInstance = ec.init(chartPie.value)

  // 直接用真实克数，不换算热量
  const p = totalProtein.value
  const c = totalCarb.value
  const f = totalFat.value

  pieInstance.setOption({
    backgroundColor: 'transparent',
    tooltip: {
      trigger: 'item',
      backgroundColor: '#0d1828', borderColor: '#1e3048',
      textStyle: { color: '#f0f4f8', fontSize: 12 },
      formatter: (params: any) =>
        `${params.marker}${params.name}　<b>${params.value}g</b>`
    },
    series: [{
      type: 'pie', radius: ['50%', '75%'], center: ['50%', '50%'],
      data: [
        { value: p, name: '蛋白质', itemStyle: { color: '#00e5a0' } },
        { value: c, name: '碳水',   itemStyle: { color: '#00b8ff' } },
        { value: f, name: '脂肪',   itemStyle: { color: '#7c6af5' } },
      ],
      label: { show: false },
      emphasis: { scale: true, scaleSize: 8 },
    }],
  })
}

const initTrend = async () => {
  await nextTick()
  const ec = (window as any).echarts
  if (!ec || !chartTrend.value) return
  if (!trendInstance) trendInstance = ec.init(chartTrend.value)

  // 调后端接口拿真实 7 天数据
  let trendData: DietDayVo[] = []
  try {
    const resp = await getDietTrendApi()
    trendData = resp.data?.data ?? []
  } catch (e) {
    console.error('[DietView] 趋势图加载失败:', e)
  }

  // 今日标签特殊处理
  const todayStr = new Date().toISOString().slice(5, 10).replace('-', '-')  // MM-DD
  const days    = trendData.map(d => d.date === todayStr ? '今日' : d.date)
  const calData = trendData.map(d => Number(d.calories) || 0)

  trendInstance.setOption({
    backgroundColor: 'transparent',
    grid: { left: 10, right: 10, top: 20, bottom: 20, containLabel: true },
    tooltip: {
      trigger: 'axis',
      backgroundColor: '#0d1828', borderColor: '#1e3048',
      textStyle: { color: '#f0f4f8', fontSize: 12 },
      formatter: (params: any[]) => {
        const bar = params.find((p: any) => p.seriesName === '摄入热量')
        const day = bar?.axisValue ?? ''
        const cal = bar?.value ?? 0
        return `${day}<br/>热量：<b style="color:#00e5a0">${cal} kcal</b>`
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
    series: [
      {
        type: 'bar', name: '摄入热量', data: calData, barWidth: 14,
        itemStyle: {
          color: { type: 'linear', x: 0, y: 0, x2: 0, y2: 1,
            colorStops: [{ offset: 0, color: '#00e5a0' },
                         { offset: 1, color: 'rgba(0,229,160,0.3)' }] },
          borderRadius: [4, 4, 0, 0]
        }
      },
      {
        type: 'line', name: '目标', symbol: 'none',
        data: Array(trendData.length).fill(1700),
        lineStyle: { color: '#f43f5e', width: 1.5, type: 'dashed' }
      },
    ],
  })
}

// ── 初始化 ────────────────────────────────────────────────────────────────
onMounted(async () => {
  await loadRecords()
  initTrend()
  refreshAi()
})
</script>

<style scoped>
.meal-section { margin-bottom: 16px; }
.meal-head    { display: flex; align-items: center; gap: 8px; margin-bottom: 8px;
                font-size: 12px; color: var(--text3); font-weight: 600; }
.food-row     { display: flex; align-items: center; gap: 8px; padding: 8px 10px;
                border-radius: 6px; background: rgba(255,255,255,.02); margin-bottom: 4px; }
.food-name    { flex: 1; font-size: 12.5px; }
.food-cal     { font-size: 12px; color: var(--accent); font-weight: 600; }
.tag          { display: inline-block; padding: 2px 7px; border-radius: 4px;
                font-size: 11px; font-weight: 600; background: var(--surface); color: var(--text2); }
.del-btn      { font-size: 11px; color: var(--text3); cursor: pointer;
                padding: 2px 4px; border-radius: 4px; transition: color .2s; }
.del-btn:hover { color: var(--danger); }

/* ── 弹窗 ── */
.modal-mask { position: fixed; inset: 0; background: rgba(0,0,0,.6);
              display: flex; align-items: center; justify-content: center; z-index: 1000; }
.modal-box  { background: var(--bg2); border: 1px solid var(--border);
              border-radius: var(--radius); padding: 24px; width: 360px; }

/* ── 自定义下拉，完全继承暗色主题 ── */
.custom-select        { position: relative; user-select: none; }
.custom-select-value  { display: flex; justify-content: space-between; align-items: center;
                        padding: 8px 12px; border-radius: 8px; cursor: pointer;
                        border: 1px solid var(--border);
                        background: var(--surface);
                        color: var(--text1);
                        font-size: 13px;
                        transition: border-color .2s; }
.custom-select-value:hover { border-color: var(--accent); }
.select-arrow         { font-size: 11px; color: var(--text3); transition: transform .2s; }
.select-arrow.open    { transform: rotate(180deg); }
.custom-select-menu   { position: absolute; top: calc(100% + 4px); left: 0; right: 0;
                        background: var(--bg2); border: 1px solid var(--border);
                        border-radius: 8px; overflow: hidden; z-index: 100;
                        box-shadow: 0 8px 24px rgba(0,0,0,.4); }
.custom-select-item   { padding: 9px 14px; font-size: 13px; color: var(--text2);
                        cursor: pointer; transition: background .15s; }
.custom-select-item:hover  { background: rgba(255,255,255,.05); color: var(--text1); }
.custom-select-item.active { color: var(--accent); background: rgba(0,229,160,.08); }

/* ── 营养预览区 ── */
.nutrition-preview { margin: 12px 0;
                     border: 1px solid var(--border);
                     border-radius: 8px;
                     padding: 12px;
                     background: rgba(255,255,255,.02);
                     min-height: 64px;
                     display: flex; align-items: center; justify-content: center; }
.preview-loading   { font-size: 12px; color: var(--text3); }
.preview-hint      { font-size: 12px; color: var(--text3); text-align: center; }
.preview-grid      { display: grid; grid-template-columns: repeat(4, 1fr);
                     width: 100%; gap: 4px; }
.preview-item      { text-align: center; }
.preview-val       { font-size: 16px; font-weight: 700; color: var(--text1); }
.preview-key       { font-size: 10px; color: var(--text3); margin-top: 2px; }
</style>