<template>
  <div>
    <div class="grid-31" style="margin-bottom:16px;align-items:stretch;">

      <!-- 健康档案表单 -->
      <div class="card" style="height:100%;box-sizing:border-box;">
        <div class="card-title">📋 健康档案</div>
        <div class="grid-2">
          <div class="form-group">
            <label class="form-label">出生日期</label>
            <input class="form-input assess-input" type="date" v-model="form.birthDate">
          </div>
          <div class="form-group">
            <label class="form-label">性别</label>
            <select class="form-input assess-select" v-model="form.gender">
              <option value="1">男</option>
              <option value="2">女</option>
              <option value="0">保密</option>
            </select>
          </div>
          <div class="form-group">
            <label class="form-label">身高 (cm)</label>
            <input class="form-input assess-input" type="number" v-model="form.height" min="50" max="250">
          </div>
          <div class="form-group">
            <label class="form-label">当前体重 (kg)</label>
            <input class="form-input assess-input" type="number" v-model="form.weight" step="0.1"
                   placeholder="保存后自动同步至趋势图">
          </div>
          <div class="form-group">
            <label class="form-label">目标体重 (kg)</label>
            <input class="form-input assess-input" type="number" v-model="form.targetWeight" step="0.1">
          </div>
          <div class="form-group">
            <label class="form-label">活动水平</label>
            <select class="form-input assess-select" v-model="form.activityLevel">
              <option value="sedentary">久坐（几乎不运动）</option>
              <option value="light">轻度（每周1-2次）</option>
              <option value="moderate">中度（每周3-5次）</option>
              <option value="active">高度（每天运动）</option>
            </select>
          </div>
        </div>

        <div class="form-group">
          <label class="form-label">健康目标</label>
          <div style="display:flex;gap:8px;flex-wrap:wrap;margin-top:4px;">
            <div v-for="g in goals" :key="g"
                 class="btn btn-sm"
                 :class="form.goal === g ? 'btn-primary' : 'btn-ghost'"
                 @click="form.goal = g">{{ g }}</div>
          </div>
        </div>

        <!-- 操作反馈提示 -->
        <div v-if="saveMsg" style="margin-bottom:8px;padding:7px 12px;border-radius:6px;font-size:12px;"
             :style="saveMsg.ok
               ? 'background:rgba(0,229,160,.1);color:var(--accent)'
               : 'background:rgba(244,63,94,.1);color:var(--warn)'">
          {{ saveMsg.text }}
        </div>

        <div style="display:flex;gap:8px;margin-top:4px;">
          <button class="btn btn-primary" @click="saveProfile" :disabled="saving || loading">
            {{ saving ? '保存中...' : '保存档案' }}
          </button>
          <button class="btn btn-ghost" @click="runAiAssess" :disabled="aiLoading || loading">
            {{ aiLoading ? '✨ AI 分析中...' : '✨ AI 综合评估' }}
          </button>
        </div>
      </div>

      <!-- 右栏：BMI + AI评分 -->
      <div style="display:flex;flex-direction:column;gap:14px;min-width:0;">

        <!-- BMI 卡片 -->
        <div class="card" style="text-align:center;flex:1;display:flex;flex-direction:column;justify-content:center;">
          <div class="card-title" style="justify-content:center;">BMI 指数</div>
          <div v-if="loading" class="skeleton-line" style="height:52px;margin:8px auto;width:80px;"></div>
          <template v-else>
            <div class="score-value" style="font-size:52px;">{{ bmi }}</div>
            <div class="score-label">{{ bmiLabel }}</div>
            <div style="margin-top:12px;">
              <div class="progress-track" style="height:8px;border-radius:8px;">
                <div class="progress-fill" :style="{ width: bmiPct + '%' }"></div>
              </div>
              <div style="display:flex;justify-content:space-between;margin-top:4px;font-size:10.5px;color:var(--text3);">
                <span>过轻 &lt;18.5</span><span>正常</span><span>超重 &gt;25</span>
              </div>
            </div>
          </template>
        </div>

        <!-- AI 健康评分卡片 -->
        <div class="card" style="text-align:center;flex:1;display:flex;flex-direction:column;justify-content:center;">
          <div class="card-title" style="justify-content:center;">AI 健康评分</div>
          <div v-if="loading" class="skeleton-line" style="height:44px;margin:8px auto;width:80px;"></div>
          <template v-else>
            <div class="score-value">{{ aiScore ?? '—' }}</div>
            <div class="score-label">综合健康评分（满分100）</div>
            <div v-if="aiBadges.length"
                 style="margin-top:10px;display:flex;justify-content:center;gap:6px;flex-wrap:wrap;">
              <div v-for="(b,i) in aiBadges" :key="b"
                   class="badge" :class="['badge-green','badge-blue','badge-orange'][i % 3]">{{ b }}</div>
            </div>
            <div v-else style="margin-top:8px;font-size:11px;color:var(--text3);">
              点击「✨ AI 综合评估」获取评分
            </div>
          </template>
        </div>

      </div>
    </div>

    <!-- AI 评估报告 -->
    <div class="card" v-if="aiReport || aiLoading">
      <div class="card-title">✨ AI 综合健康评估报告</div>
      <div v-if="aiLoading"
           style="display:flex;align-items:center;gap:10px;color:var(--text3);font-size:13px;">
        <span style="animation:spin 1s linear infinite;display:inline-block;">⏳</span>
        AI 正在分析您的健康数据，请稍候...
      </div>
      <div v-else style="font-size:13px;line-height:1.9;color:var(--text2);" v-html="aiReport"></div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { getProfileApi, saveProfileApi, runAiAssessApi } from '../api/assess'

const goals = ['减重', '保持体重', '增肌', '提升体能']

const loading   = ref(true)
const saving    = ref(false)
const aiLoading = ref(false)

const form = ref({
  birthDate:     '',
  gender:        '1',
  height:        170,
  weight:        65,
  targetWeight:  60,
  activityLevel: 'moderate',
  goal:          '减重',
})

const aiScore  = ref<number | null>(null)
const aiBadges = ref<string[]>([])
const aiReport = ref('')
const saveMsg  = ref<{ ok: boolean; text: string } | null>(null)

// ── BMI 实时计算 ──────────────────────────────────────────────────────────────
const bmi = computed(() => {
  const h = Number(form.value.height) / 100
  const w = Number(form.value.weight)
  if (!h || !w) return '—'
  return (w / (h * h)).toFixed(1)
})
const bmiPct = computed(() => {
  const b = parseFloat(bmi.value)
  return isNaN(b) ? 0 : Math.min(100, Math.max(0, ((b - 15) / 20) * 100))
})
const bmiLabel = computed(() => {
  const b = parseFloat(bmi.value)
  if (isNaN(b)) return ''
  if (b < 18.5) return '偏轻（< 18.5）'
  if (b < 25)   return '正常范围（18.5 - 24.9）'
  if (b < 30)   return '超重（25 - 29.9）'
  return '肥胖（≥ 30）'
})

// ── 工具：将数值字段安全转换，0 或 NaN 返回 undefined（不发给后端）────────────
const safeNum = (v: number | string): number | undefined => {
  const n = Number(v)
  return (isNaN(n) || n <= 0) ? undefined : n
}

// ── 初始化：拉取档案回显 ──────────────────────────────────────────────────────
onMounted(async () => {
  try {
    const resp = await getProfileApi()
    const d = resp.data?.data
    if (d) {
      if (d.birthDate)      form.value.birthDate     = d.birthDate
      if (d.gender != null) form.value.gender        = String(d.gender)
      if (d.height)         form.value.height        = Number(d.height)
      if (d.targetWeight)   form.value.targetWeight  = Number(d.targetWeight)
      if (d.activityLevel)  form.value.activityLevel = d.activityLevel
      if (d.goal)           form.value.goal          = d.goal
      if (d.weight)         form.value.weight        = Number(d.weight)
      if (d.healthScore != null) aiScore.value  = d.healthScore
      if (d.aiAssessment)        aiReport.value = d.aiAssessment
    }
  } catch (e) {
    console.error('[AssessView] 加载档案失败:', e)
  } finally {
    loading.value = false
  }
})

// ── 保存档案 ──────────────────────────────────────────────────────────────────
const saveProfile = async () => {
  saving.value  = true
  saveMsg.value = null
  try {
    await saveProfileApi({
      // birthDate 为空字符串时不传，避免后端 LocalDate.parse("") 抛异常
      birthDate:     form.value.birthDate || undefined,
      // gender 直接传数字
      gender:        Number(form.value.gender),
      // ★ safeNum 过滤：0 / NaN / 负数 一律不传，后端保留数据库原值
      height:        safeNum(form.value.height),
      weight:        safeNum(form.value.weight),
      targetWeight:  safeNum(form.value.targetWeight),
      activityLevel: form.value.activityLevel,
      goal:          form.value.goal,
    })
    saveMsg.value = { ok: true, text: '✅ 保存成功！体重已同步至看板趋势图' }
  } catch (e: any) {
    console.error('[AssessView] 保存失败:', e)
    // 显示更具体的错误信息，方便排查
    const status = e?.response?.status
    const msg = status === 401 ? '登录已过期，请重新登录'
              : status === 400 ? '数据格式有误，请检查输入'
              : '保存失败，请检查网络或重新登录'
    saveMsg.value = { ok: false, text: '❌ ' + msg }
  } finally {
    saving.value = false
    setTimeout(() => { saveMsg.value = null }, 4000)
  }
}

// ── AI 综合评估 ───────────────────────────────────────────────────────────────
const runAiAssess = async () => {
  aiLoading.value = true
  aiReport.value  = ''
  try {
    const resp = await runAiAssessApi()
    const d = resp.data?.data
    if (d) {
      aiReport.value = d.report  ?? ''
      aiScore.value  = d.score   ?? null
      aiBadges.value = d.badges  ?? []
    }
  } catch (e) {
    console.error('[AssessView] AI 评估失败:', e)
    aiReport.value = '<span style="color:var(--warn)">AI 评估暂时不可用，请稍后重试。</span>'
  } finally {
    aiLoading.value = false
  }
}
</script>

<style scoped>
.score-value {
  font-size: 44px; font-weight: 700; letter-spacing: -2px;
  background: linear-gradient(135deg, var(--accent), var(--accent2));
  -webkit-background-clip: text; -webkit-text-fill-color: transparent;
}
.score-label { font-size: 12px; color: var(--text3); margin-top: 4px; }

.badge { display: inline-flex; align-items: center; padding: 3px 8px; border-radius: 20px; font-size: 10.5px; font-weight: 600; }
.badge-green  { background: rgba(0,229,160,.12); color: var(--accent); }
.badge-blue   { background: rgba(0,184,255,.12); color: var(--accent2); }
.badge-orange { background: rgba(245,158,11,.12); color: var(--warn); }

/* ── 修复：input/select 在暗色主题下 focus 变白色背景 ───────────── */
.assess-input,
.assess-input:hover,
.assess-input:focus,
.assess-input:active {
  background-color: var(--surface) !important;
  color: var(--text) !important;
  -webkit-text-fill-color: var(--text) !important;
  border-color: var(--border);
  outline: none;
}
.assess-input:focus { border-color: var(--accent) !important; box-shadow: 0 0 0 2px rgba(0,229,160,.15); }
.assess-input:-webkit-autofill,
.assess-input:-webkit-autofill:hover,
.assess-input:-webkit-autofill:focus {
  -webkit-box-shadow: 0 0 0 1000px var(--surface) inset !important;
  -webkit-text-fill-color: var(--text) !important;
}
.assess-input[type="date"]::-webkit-calendar-picker-indicator { filter: invert(0.7); cursor: pointer; }
.assess-input[type="number"]::-webkit-inner-spin-button,
.assess-input[type="number"]::-webkit-outer-spin-button { opacity: 0.4; }

.assess-select,
.assess-select:hover,
.assess-select:focus,
.assess-select:active {
  background-color: var(--surface) !important;
  color: var(--text) !important;
  border-color: var(--border);
  outline: none;
  appearance: none; -webkit-appearance: none;
  background-image: url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' width='12' height='8' viewBox='0 0 12 8'%3E%3Cpath d='M1 1l5 5 5-5' stroke='%234d6275' stroke-width='1.5' fill='none' stroke-linecap='round'/%3E%3C/svg%3E");
  background-repeat: no-repeat; background-position: right 12px center; padding-right: 32px; cursor: pointer;
}
.assess-select:focus { border-color: var(--accent) !important; box-shadow: 0 0 0 2px rgba(0,229,160,.15); }
.assess-select option { background-color: #0d1828; color: var(--text); }

.skeleton-line {
  border-radius: 6px;
  background: linear-gradient(90deg, var(--border) 25%, rgba(255,255,255,.06) 50%, var(--border) 75%);
  background-size: 200% 100%; animation: shimmer 1.4s infinite;
}
@keyframes shimmer { to { background-position: -200% 0; } }
@keyframes spin    { to { transform: rotate(360deg); } }
</style>