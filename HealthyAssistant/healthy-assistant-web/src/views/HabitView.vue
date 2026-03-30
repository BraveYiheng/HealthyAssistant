<template>
  <div>
    <div class="grid-31" style="margin-bottom:16px;align-items:stretch;">

      <!-- ── 今日打卡 ── -->
      <div class="card" style="display:flex;flex-direction:column;">
        <div class="card-title" style="justify-content:space-between;">
          ✅ 今日打卡（{{ todayDate }}）
          <div style="display:flex;gap:8px;">
            <button class="btn btn-ghost btn-sm" @click="confirmReset" :disabled="resetting">
              {{ resetting ? '重置中…' : '🔄 重置习惯' }}
            </button>
            <button class="btn btn-ghost btn-sm" @click="showAddHabit = true">+ 添加习惯</button>
          </div>
        </div>

        <div v-if="listLoading"
             style="font-size:12.5px;color:var(--text3);padding:16px 0;text-align:center;">
          ⏳ 加载中...
        </div>
        <div v-else-if="habits.length === 0"
             style="font-size:12.5px;color:var(--text3);padding:16px 0;text-align:center;">
          暂无习惯，点击「+ 添加习惯」创建第一个习惯吧
        </div>
        <div v-else ref="habitListEl" class="habit-list habit-list-scroll">
          <div v-for="h in habits" :key="h.id" :data-id="h.id"
               class="habit-item"
               :class="{ 'is-dragging': drag && drag.draggingId === h.id }">
            <!-- 拖拽把手 -->
            <span class="drag-handle" title="按住拖拽排序"
              @mousedown.prevent="startDrag($event, h)"
              @touchstart.prevent="startDragTouch($event, h)"
            >⠿</span>
            <!-- 打卡圆圈 -->
            <div class="habit-check" :class="{ done: h.doneToday }" @click="toggleHabit(h)">
              {{ h.doneToday ? '✓' : '' }}
            </div>
            <span class="habit-icon">{{ h.icon }}</span>
            <!-- 名称 + 目标天数 -->
            <div class="habit-info">
              <span class="habit-name"
                :style="{ textDecoration: h.doneToday ? 'line-through' : 'none',
                          color: h.doneToday ? 'var(--text3)' : '' }">
                {{ h.name }}
              </span>
              <span class="habit-target">目标 {{ h.targetDays ?? 21 }} 天</span>
            </div>
            <!-- 🔥 连续天数 -->
            <div class="habit-streak-block">
              <span class="habit-streak">🔥 {{ h.consecutiveDays }}天</span>
              <span class="habit-streak-sub">连续打卡</span>
            </div>
            <!-- 删除 -->
            <span class="del-btn" @click="removeHabit(h)" title="删除习惯">✕</span>
          </div>
        </div>

        <!-- 删除失败提示（3秒后自动消失）-->
        <div v-if="deleteError"
             style="font-size:12px;color:var(--danger);margin-top:8px;padding:0 2px;">
          ⚠ {{ deleteError }}
        </div>
      </div>

      <!-- ── 统计面板 ── -->
      <div style="display:flex;flex-direction:column;gap:14px;height:100%;">

        <div class="card" style="text-align:center;flex:1;display:flex;flex-direction:column;justify-content:center;">
          <div class="card-title" style="justify-content:center;">今日完成率</div>
          <div class="score-value">{{ stats.rate }}%</div>
          <div class="score-label">已完成 {{ stats.doneCount }} / {{ stats.totalCount }} 项</div>
          <div style="margin-top:12px;">
            <div class="progress-track" style="height:8px;border-radius:8px;">
              <div class="progress-fill" :style="{ width: stats.rate + '%' }"></div>
            </div>
          </div>
        </div>

        <div class="card" style="text-align:center;flex:1;display:flex;flex-direction:column;justify-content:center;">
          <div class="card-title" style="justify-content:center;">各习惯平均完成进度</div>
          <div class="score-value">{{ stats.rate30 }}%</div>
          <div class="score-label">最长连续打卡 {{ stats.totalStreakDays }} 天</div>
        </div>

      </div>
    </div>

    <!-- ── 各习惯完成进度 ── -->
    <div class="card" style="margin-bottom:16px;">
      <div class="card-title">📈 各习惯完成进度</div>
      <div v-if="progressLoading" style="font-size:12.5px;color:var(--text3);padding:8px 0;">
        ⏳ 加载中...
      </div>
      <div v-else-if="progress.length === 0"
           style="font-size:12.5px;color:var(--text3);padding:8px 0;">
        暂无进度数据，开始打卡后这里会显示数据
      </div>
      <div v-else style="display:flex;flex-direction:column;gap:18px;margin-top:8px;">
        <div v-for="p in progress" :key="p.habitId">

          <!-- 第一行：习惯名 + 完成率百分比 -->
          <div style="display:flex;justify-content:space-between;align-items:center;margin-bottom:5px;">
            <span style="font-size:13px;font-weight:500;">{{ p.icon }} {{ p.name }}</span>
            <b style="font-size:13px;" :style="{ color: rateTextColor(p.rate) }">{{ p.rate }}%</b>
          </div>

          <!-- 第二行：打卡详情文字（让用户秒懂） -->
          <div style="display:flex;justify-content:space-between;align-items:center;
                      font-size:11px;color:var(--text3);margin-bottom:6px;">
            <span>
              已打卡 <b style="color:var(--text2);font-size:12px;">{{ p.doneDays }}</b> 天
              &nbsp;/&nbsp;
              目标 <b style="color:var(--text2);font-size:12px;">{{ p.targetDays }}</b> 天
              &nbsp;·&nbsp;
              完成率 = {{ p.doneDays }}/{{ p.targetDays }}
            </span>
            <!-- 连续打卡天数（从列表数据取，无需额外请求） -->
            <span v-if="streakMap[p.habitId] > 0" style="color:var(--accent);font-weight:600;">
              🔥 连续{{ streakMap[p.habitId] }}天
            </span>
          </div>

          <!-- 进度条 -->
          <div class="progress-track">
            <div class="progress-fill"
                 :style="{ width: p.rate + '%', background: rateColor(p.rate) }"></div>
          </div>

        </div>
      </div>
    </div>

    <!-- ── 打卡热力图 ── -->
    <div class="card">
      <div class="card-title">🔥 打卡热力图（近90天）</div>
      <div v-if="heatmapLoading" style="font-size:12px;color:var(--text3);padding:8px 0;">
        ⏳ 加载中...
      </div>
      <div v-else>
        <div style="display:flex;gap:2px;margin-bottom:4px;font-size:10px;color:var(--text3);">
          <span v-for="(m, i) in heatmapMonths" :key="i"
                :style="{ marginLeft: i === 0 ? '0' : m.offset + 'px' }">
            {{ m.label }}
          </span>
        </div>
        <div class="heatmap-grid">
          <div
            v-for="(c, i) in heatmap" :key="i"
            class="heatmap-cell" :class="'l' + c.level"
            :title="`${c.date}  ${c.level === 0 ? '未打卡' : c.level === 4 ? '全部完成' : '部分完成'}`"
          ></div>
        </div>
        <div style="display:flex;align-items:center;gap:6px;margin-top:10px;font-size:10.5px;color:var(--text3);">
          <span>少</span>
          <div style="display:flex;gap:2px;">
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

    <!-- ── 添加自定义习惯弹窗 ── -->
    <div v-if="showAddHabit" class="modal-mask" @click.self="closeAddDialog">
      <div class="modal-box">
        <div style="font-size:15px;font-weight:700;margin-bottom:16px;">➕ 添加自定义习惯</div>

        <!-- 图标选择器 -->
        <div class="form-group">
          <label class="form-label">选择图标</label>
          <div class="icon-picker">
            <div
              v-for="emoji in iconOptions" :key="emoji"
              class="icon-option" :class="{ selected: newHabit.icon === emoji }"
              @click="newHabit.icon = emoji"
            >{{ emoji }}</div>
          </div>
          <!-- 也支持手动输入自定义 emoji -->
          <input class="form-input" style="margin-top:8px;"
                 type="text" v-model="newHabit.icon"
                 placeholder="或直接输入任意 emoji" maxlength="2">
        </div>

        <!-- 习惯名称 -->
        <div class="form-group">
          <label class="form-label">习惯名称</label>
          <input class="form-input" type="text" v-model="newHabit.name"
                 placeholder="如：每天读书30分钟">
        </div>

        <!-- 目标天数 -->
        <div class="form-group">
          <label class="form-label">目标坚持天数</label>
          <div class="days-picker">
            <div
              v-for="d in daysOptions" :key="d"
              class="days-option" :class="{ selected: newHabit.targetDays === d }"
              @click="newHabit.targetDays = d"
            >{{ d }}天</div>
          </div>
        </div>

        <div v-if="addError" style="color:var(--danger);font-size:12px;margin-bottom:8px;">
          {{ addError }}
        </div>
        <div style="display:flex;gap:8px;margin-top:4px;">
          <button class="btn btn-primary" @click="addCustomHabit" :disabled="adding">
            {{ adding ? '添加中...' : '添加' }}
          </button>
          <button class="btn btn-ghost" @click="closeAddDialog">取消</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, nextTick } from 'vue'
import {
  getHabitListApi, createHabitApi, deleteHabitApi, reorderHabitsApi, resetHabitsApi,
  toggleCheckInApi, getHabitStatsApi, getHabitProgressApi, getHabitHeatmapApi,
  type HabitWithStatusVo, type HabitVo, type HabitProgressVo,
  type HabitTodayStatsVo, type HeatmapCellVo,
} from '../api/habit'

// ── 状态 ──────────────────────────────────────────────────────────────────────
const listLoading     = ref(true)
const heatmapLoading  = ref(true)
const progressLoading = ref(true)
const adding          = ref(false)
const resetting       = ref(false)
const addError        = ref('')
const deleteError     = ref('')
const showAddHabit    = ref(false)

const habits      = ref<HabitWithStatusVo[]>([])
const habitListEl = ref<HTMLElement>()
const progress = ref<HabitProgressVo[]>([])
const heatmap  = ref<HeatmapCellVo[]>([])
const stats    = ref<HabitTodayStatsVo>({
  totalCount: 0, doneCount: 0, rate: 0, rate30: 0, totalStreakDays: 0,
})
const newHabit  = ref({ icon: '⭐', name: '', targetDays: 21 })

const iconOptions = [
  '💧','🍳','🚫','🥘','👟','🏃','🤸','💪',
  '🌙','⏰','📵','🧘','📖','📝','🚭','🍵',
  '⭐','🎯','🔥','💡','🏋️','🚴','🧗','🎵',
  '✍️','🧹','🌿','💊','🫁','🧠',
]
const daysOptions = [7, 14, 21, 30, 60, 90]
const todayDate = new Date().toISOString().slice(0, 10)

// ── 热力图月份标签 ────────────────────────────────────────────────────────────
const heatmapMonths = computed(() => {
  if (!heatmap.value.length) return []
  const CELL_W = 14
  const months: { label: string; offset: number }[] = []
  let lastMonth = -1
  heatmap.value.forEach((c, i) => {
    const m = new Date(c.date).getMonth() + 1
    if (m !== lastMonth) {
      months.push({ label: `${m}月`, offset: i === 0 ? 0 : CELL_W })
      lastMonth = m
    }
  })
  return months
})

// ── 辅助 ──────────────────────────────────────────────────────────────────────
const rateColor = (r: number) => {
  if (r >= 80) return 'linear-gradient(90deg,var(--accent),var(--accent2))'
  if (r >= 60) return 'linear-gradient(90deg,var(--accent2),var(--accent3))'
  return 'linear-gradient(90deg,var(--warn),var(--danger))'
}
const rateTextColor = (r: number) =>
  r >= 80 ? 'var(--accent)' : r >= 60 ? 'var(--accent3)' : 'var(--warn)'

// habitId → 连续打卡天数（从今日列表数据派生，进度条区复用，不额外请求）
const streakMap = computed(() => {
  const map: Record<number, number> = {}
  habits.value.forEach(h => { map[h.id] = h.consecutiveDays })
  return map
})

// ── 数据加载 ──────────────────────────────────────────────────────────────────
const loadHabits = async () => {
  listLoading.value = true
  try {
    // resp.data = ApiResponse<HabitWithStatusVo[]>
    // resp.data.data = HabitWithStatusVo[]（含 consecutiveDays、targetDays）
    habits.value = (await getHabitListApi()).data.data ?? []
  } catch (e) {
    console.error('[Habit] 列表加载失败:', e)
    habits.value = []
  } finally {
    listLoading.value = false

  }
}

const loadStats = async () => {
  try {
    const d = (await getHabitStatsApi()).data.data
    if (d) stats.value = d
  } catch (e) { console.error('[Habit] 统计加载失败:', e) }
}

const loadProgress = async () => {
  progressLoading.value = true
  try {
    progress.value = (await getHabitProgressApi()).data.data ?? []
  } catch (e) {
    console.error('[Habit] 进度加载失败:', e)
    progress.value = []
  } finally {
    progressLoading.value = false
  }
}

const loadHeatmap = async () => {
  heatmapLoading.value = true
  try {
    heatmap.value = (await getHabitHeatmapApi()).data.data ?? []
  } catch (e) {
    console.error('[Habit] 热力图加载失败:', e)
    heatmap.value = []
  } finally {
    heatmapLoading.value = false
  }
}

const refreshDynamic = () =>
  Promise.all([loadHabits(), loadStats(), loadProgress()])

// ── 打卡 / 取消打卡（乐观更新 + 后端真实值覆盖）─────────────────────────────
const toggleHabit = async (h: HabitWithStatusVo) => {
  h.doneToday = !h.doneToday   // 乐观更新，UI 立即响应
  try {
    const result = (await toggleCheckInApi(h.id)).data.data
    // ★ 用后端返回的真实 consecutiveDays 覆盖（后端查 habit_log 实时算）
    h.doneToday       = result.isDone
    h.consecutiveDays = result.consecutiveDays
    await Promise.all([loadStats(), loadProgress()])
  } catch (e) {
    h.doneToday = !h.doneToday   // 失败回滚
    console.error('[Habit] 打卡失败:', e)
  }
}

// ── 删除习惯 ──────────────────────────────────────────────────────────────────
const removeHabit = async (h: HabitWithStatusVo) => {
  deleteError.value = ''
  const backup = [...habits.value]
  habits.value = habits.value.filter(item => item.id !== h.id)  // 乐观移除

  try {
    const resp = await deleteHabitApi(h.id)
    // ★ 后端返回 200 但 code=400（业务错误，如删系统预设）→ 回滚并提示
    if (resp.data.code !== 200) {
      habits.value = backup
      deleteError.value = resp.data.message || '删除失败'
      setTimeout(() => { deleteError.value = '' }, 3000)
      return
    }
    await Promise.all([loadStats(), loadProgress()])
  } catch (e: any) {
    // HTTP 错误（4xx/5xx）→ 回滚
    habits.value = backup
    deleteError.value = e?.response?.data?.message || '删除失败，请重试'
    setTimeout(() => { deleteError.value = '' }, 3000)
    console.error('[Habit] 删除失败:', e)
  }
}

// ── 添加自定义习惯 ────────────────────────────────────────────────────────────
const closeAddDialog = () => {
  showAddHabit.value = false
  addError.value     = ''
  newHabit.value     = { icon: '⭐', name: '', targetDays: 21 }
}

const addCustomHabit = async () => {
  addError.value = ''
  if (!newHabit.value.name.trim()) { addError.value = '请填写习惯名称'; return }
  adding.value = true
  try {
    await createHabitApi({
      icon:       newHabit.value.icon.trim() || '⭐',
      name:       newHabit.value.name.trim(),
      category:   'other',
      targetDays: newHabit.value.targetDays,
    })
    closeAddDialog()
    await refreshDynamic()
  } catch (e: any) {
    addError.value = e?.response?.data?.message || '添加失败，请重试'
  } finally {
    adding.value = false
  }
}



// ── 原生拖拽排序（不依赖任何第三方库）────────────────────────────────────────
interface DragState {
  draggingId:  number   // 正在拖的 habit id
  draggingIdx: number   // 当前在数组中的下标（随 splice 实时更新）
  lastY:       number   // ★ 上一次 mousemove 的 Y（不是起始 Y！）
  accY:        number   // ★ 未消耗的 Y 累积量（不足一格时暂存）
  itemH:       number   // 单个 item 高度（含 gap）
}
const drag = ref<DragState | null>(null)

const getItemH = () => {
  if (!habitListEl.value) return 60
  const el = habitListEl.value.querySelector('.habit-item') as HTMLElement | null
  return el ? el.offsetHeight + 8 : 60   // 8 = gap
}

const startDrag = (e: MouseEvent, h: any) => {
  drag.value = {
    draggingId:  h.id,
    draggingIdx: habits.value.findIndex(x => x.id === h.id),
    lastY:       e.clientY,
    accY:        0,
    itemH:       getItemH(),
  }
  window.addEventListener('mousemove', onDragMove)
  window.addEventListener('mouseup',   onDragEnd)
}

const startDragTouch = (e: TouchEvent, h: any) => {
  drag.value = {
    draggingId:  h.id,
    draggingIdx: habits.value.findIndex(x => x.id === h.id),
    lastY:       e.touches[0].clientY,
    accY:        0,
    itemH:       getItemH(),
  }
  window.addEventListener('touchmove', onDragMoveTouch, { passive: false })
  window.addEventListener('touchend',  onDragEnd)
}

const applyDragMove = (currentY: number) => {
  if (!drag.value) return
  const d = drag.value

  // ★ 用增量（本次 Y - 上次 Y），不用总位移
  d.accY += currentY - d.lastY
  d.lastY = currentY

  // 累积量超过一格才移动，避免抖动
  const steps = Math.trunc(d.accY / d.itemH)
  if (steps === 0) return
  d.accY -= steps * d.itemH   // 消耗掉整数格，剩余保留

  const newIdx = Math.max(0, Math.min(habits.value.length - 1, d.draggingIdx + steps))
  if (newIdx === d.draggingIdx) return

  // splice 移动
  const arr = [...habits.value]
  const [item] = arr.splice(d.draggingIdx, 1)
  arr.splice(newIdx, 0, item)
  habits.value    = arr
  d.draggingIdx   = newIdx
}

const onDragMove = (e: MouseEvent) => applyDragMove(e.clientY)

const onDragMoveTouch = (e: TouchEvent) => {
  e.preventDefault()
  applyDragMove(e.touches[0].clientY)
}

const onDragEnd = async () => {
  window.removeEventListener('mousemove',  onDragMove)
  window.removeEventListener('mouseup',    onDragEnd)
  window.removeEventListener('touchmove',  onDragMoveTouch)
  window.removeEventListener('touchend',   onDragEnd)
  if (!drag.value) return
  const newOrder = habits.value.map(h => h.id)
  drag.value = null
  try {
    await reorderHabitsApi(newOrder)
  } catch (e) {
    console.error('[Habit] 保存排序失败:', e)
    await loadHabits()
  }
}

// ── 重置习惯 ──────────────────────────────────────────────────────────────────
const confirmReset = async () => {
  if (!confirm('确认重置习惯？\n这将清除您当前所有习惯，并按系统预设重新导入。\n打卡记录不会丢失。')) return
  resetting.value = true
  try {
    const res = await resetHabitsApi()
    const count = res.data.data ?? 0
    await refreshDynamic()
    alert(`重置成功，已导入 ${count} 个预设习惯`)
  } catch (e: any) {
    alert(e?.response?.data?.message || '重置失败，请重试')
  } finally {
    resetting.value = false
  }
}

// ── 初始化 ────────────────────────────────────────────────────────────────────
onMounted(() => {
  Promise.all([loadHabits(), loadStats(), loadProgress(), loadHeatmap()])
})
</script>

<style scoped>
.habit-list { display: flex; flex-direction: column; gap: 8px; margin-top: 4px; }

/* 拖拽把手 */
.icon-picker {
  display: flex; flex-wrap: wrap; gap: 6px; padding: 6px 0;
}
.icon-option {
  width: 34px; height: 34px; border-radius: 8px; font-size: 18px;
  display: flex; align-items: center; justify-content: center;
  cursor: pointer; border: 1.5px solid transparent;
  background: var(--surface); transition: all .15s;
}
.icon-option:hover   { border-color: var(--borderH); background: var(--surfaceH); }
.icon-option.selected { border-color: var(--accent); background: rgba(0,229,160,.1); }

.days-picker {
  display: flex; gap: 8px; flex-wrap: wrap; padding: 4px 0;
}
.days-option {
  padding: 5px 14px; border-radius: 20px; font-size: 12.5px; font-weight: 600;
  cursor: pointer; border: 1.5px solid var(--border);
  color: var(--text2); background: var(--surface); transition: all .15s;
}
.days-option:hover    { border-color: var(--borderH); color: var(--text1); }
.days-option.selected { border-color: var(--accent); color: var(--accent);
                        background: rgba(0,229,160,.1); }

.drag-handle {
  font-size: 16px; color: var(--text3); cursor: grab;
  padding: 0 4px; flex-shrink: 0;
  user-select: none; transition: color .2s;
  touch-action: none;
}
.drag-handle:hover  { color: var(--accent); }
.drag-handle:active { cursor: grabbing; }

/* 正在拖拽的元素高亮 */
.is-dragging {
  opacity: 0.55;
  border-color: var(--accent) !important;
  box-shadow: 0 4px 20px rgba(0,229,160,.25);
  transform: scale(1.01);
}
/* 习惯列表固定高度可滚动 */
.habit-list-scroll {
  max-height: 440px;
  overflow-y: auto;
  overflow-x: visible;
  padding-right: 4px;
  position: relative;
  scrollbar-width: thin;
  scrollbar-color: var(--border) transparent;
}
.habit-list-scroll::-webkit-scrollbar { width: 4px; }
.habit-list-scroll::-webkit-scrollbar-track { background: transparent; }
.habit-list-scroll::-webkit-scrollbar-thumb { background: var(--border); border-radius: 2px; }
.habit-item {
  display: flex; align-items: center; gap: 12px;
  padding: 12px 14px; border-radius: var(--radius-sm);
  background: var(--surface); border: 1px solid var(--border); transition: border-color .2s;
}
.habit-item:hover { border-color: var(--borderH); }

.habit-check {
  width: 22px; height: 22px; border-radius: 50%; border: 2px solid var(--border);
  flex-shrink: 0; cursor: pointer;
  display: flex; align-items: center; justify-content: center;
  transition: all .2s; font-size: 12px;
}
.habit-check.done { background: var(--accent); border-color: var(--accent); color: #000; }

.habit-icon   { font-size: 16px; flex-shrink: 0; }

/* 名称 + 目标天数竖排 */
.habit-info   { display: flex; flex-direction: column; flex: 1; gap: 1px; min-width: 0; }
.habit-name   { font-size: 13px; font-weight: 500; transition: color .2s;
                white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }
.habit-target { font-size: 10px; color: var(--text3); }

.habit-streak-block { display: flex; flex-direction: column; align-items: flex-end;
                      flex-shrink: 0; gap: 1px; }
.habit-streak     { font-size: 12px; color: var(--accent); font-weight: 700;
                    white-space: nowrap; }
.habit-streak-sub { font-size: 9.5px; color: var(--text3); white-space: nowrap; }
.del-btn      { font-size: 11px; color: var(--text3); cursor: pointer;
                padding: 2px 4px; border-radius: 4px; transition: color .2s; flex-shrink: 0; }
.del-btn:hover { color: var(--danger); }

.score-value {
  font-size: 44px; font-weight: 700; letter-spacing: -2px;
  background: linear-gradient(135deg, var(--accent), var(--accent2));
  -webkit-background-clip: text; -webkit-text-fill-color: transparent;
}
.score-label { font-size: 12px; color: var(--text3); margin-top: 4px; }


.progress-label { display: flex; justify-content: space-between; font-size: 12px; color: var(--text2); }
.progress-track { height: 6px; border-radius: 4px; background: var(--border); overflow: hidden; }
.progress-fill  { height: 100%; border-radius: 4px; transition: width .4s ease; }

.heatmap-grid { display: flex; gap: 2px; flex-wrap: wrap; padding: 4px 0; }
.heatmap-cell { width: 12px; height: 12px; border-radius: 2px; background: var(--border); transition: opacity .15s; }
.heatmap-cell:hover { opacity: .75; }
.heatmap-cell.l0 { background: var(--border); }
.heatmap-cell.l1 { background: rgba(0,229,160,.2); }
.heatmap-cell.l2 { background: rgba(0,229,160,.45); }
.heatmap-cell.l3 { background: rgba(0,229,160,.75); }
.heatmap-cell.l4 { background: var(--accent); }

.modal-mask { position: fixed; inset: 0; background: rgba(0,0,0,.6);
              display: flex; align-items: center; justify-content: center; z-index: 1000; }
.modal-box  { background: var(--bg2); border: 1px solid var(--border);
              border-radius: var(--radius); padding: 24px; width: 360px; }
.btn-sm { padding: 4px 12px; font-size: 11.5px; }
</style>