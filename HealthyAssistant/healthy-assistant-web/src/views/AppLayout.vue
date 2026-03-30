<template>
  <div class="app-shell">
    <!-- Sidebar -->
    <aside class="sidebar">
      <div class="sidebar-logo">
        <div class="sidebar-logo-icon">🌿</div>
        <div>
          <div class="sidebar-logo-text">HealthAI</div>
          <div style="font-size:10px;color:var(--text3);letter-spacing:.08em;">HEALTH ASSISTANT</div>
        </div>
      </div>

      <nav class="sidebar-nav">
        <div class="nav-section">用户功能</div>
        <RouterLink to="/dashboard" class="nav-item">
          <span class="nav-icon">🏠</span> 健康看板
        </RouterLink>
        <RouterLink to="/assess" class="nav-item">
          <span class="nav-icon">🩺</span> 健康评估
        </RouterLink>
        <RouterLink to="/diet" class="nav-item">
          <span class="nav-icon">🍽️</span> 饮食管理
        </RouterLink>
        <RouterLink to="/exercise" class="nav-item">
          <span class="nav-icon">🏃</span> 运动管理
        </RouterLink>
        <RouterLink to="/sleep" class="nav-item">
          <span class="nav-icon">😴</span> 睡眠管理
        </RouterLink>
        <RouterLink to="/habit" class="nav-item">
          <span class="nav-icon">✅</span> 习惯管理
        </RouterLink>
        <RouterLink to="/chat" class="nav-item">
          <span class="nav-icon">💬</span> 智能问答
        </RouterLink>
      </nav>

      <!-- User area -->
      <div class="sidebar-user">
        <!-- Click to open profile drawer -->
        <div class="user-clickable" @click="openProfile" title="查看个人资料">
          <div class="user-avatar">{{ avatarChar }}</div>
          <div class="user-info">
            <div class="user-name">{{ displayName }}</div>
            <div class="user-role">普通用户</div>
          </div>
        </div>
        <!-- Logout: door-with-arrow SVG icon -->
        <button class="logout-btn" @click="handleLogout" title="退出登录">
          <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor"
               stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
            <path d="M9 21H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h4"/>
            <polyline points="16 17 21 12 16 7"/>
            <line x1="21" y1="12" x2="9" y2="12"/>
          </svg>
        </button>
      </div>
    </aside>

    <!-- Main -->
    <div class="main-content">
      <header class="page-header">
        <div>
          <span class="page-title">{{ pageTitle }}</span>
          <span class="page-subtitle">{{ pageSub }}</span>
        </div>
        <div style="margin-left:auto;display:flex;align-items:center;gap:10px;">
          <div style="font-size:12px;color:var(--text3);">{{ todayStr }}</div>
          <div style="width:8px;height:8px;border-radius:50%;background:var(--danger);flex-shrink:0;"></div>
        </div>
      </header>

      <div class="page-content">
        <RouterView />
      </div>
    </div>

    <!-- ═══════════════════════════════════════
         Profile Drawer
    ═══════════════════════════════════════ -->
    <transition name="drawer-fade">
      <div v-if="profileOpen" class="drawer-mask" @click.self="profileOpen = false">
        <div class="drawer">

          <!-- Drawer header -->
          <div class="drawer-header">
            <span class="drawer-title">个人资料</span>
            <button class="drawer-close" @click="profileOpen = false">
              <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor"
                   stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                <line x1="18" y1="6" x2="6" y2="18"/>
                <line x1="6" y1="6" x2="18" y2="18"/>
              </svg>
            </button>
          </div>

          <!-- Avatar + basic info -->
          <div class="drawer-hero">
            <div class="drawer-avatar">{{ avatarChar }}</div>
            <div class="drawer-hero-name">{{ displayName }}</div>
            <div class="drawer-hero-uid">UID: {{ user?.id ?? '—' }}</div>
          </div>

          <!-- Read-only account info -->
          <div class="drawer-section-label">账号信息</div>
          <div class="info-row">
            <span class="info-k">用户名</span>
            <span class="info-v">{{ user?.username ?? '—' }}</span>
          </div>
          <div class="info-row">
            <span class="info-k">邮箱</span>
            <span class="info-v">{{ user?.email || '未设置' }}</span>
          </div>
          <div class="info-row">
            <span class="info-k">角色</span>
            <span class="info-v">
              <span class="badge badge-blue">{{ user?.role === 1 ? '管理员' : '普通用户' }}</span>
            </span>
          </div>
          <div class="info-row">
            <span class="info-k">账号状态</span>
            <span class="info-v"><span class="badge badge-green">● 正常</span></span>
          </div>

          <!-- Editable fields -->
          <div class="drawer-section-label" style="margin-top:20px;">编辑资料</div>

          <div class="d-form-group">
            <label class="form-label">昵称</label>
            <input class="form-input" type="text" v-model="editForm.nickname"
                   placeholder="请输入昵称" maxlength="20">
          </div>

          <div class="d-form-group">
            <label class="form-label">邮箱</label>
            <input class="form-input" type="email" v-model="editForm.email"
                   placeholder="请输入邮箱">
          </div>

          <div class="d-form-group">
            <label class="form-label">
              新密码
              <span style="color:var(--text3);font-weight:400;font-size:10px;margin-left:4px;">不修改请留空</span>
            </label>
            <input class="form-input" type="password" v-model="editForm.password"
                   placeholder="留空则不修改密码" autocomplete="new-password">
          </div>

          <div style="padding:0 20px;">
            <button class="btn btn-primary"
                    style="width:100%;justify-content:center;"
                    @click="saveProfile" :disabled="saving">
              {{ saving ? '保存中...' : '保存修改' }}
            </button>
          </div>

          <!-- Feedback tip -->
          <transition name="tip-fade">
            <div v-if="saveTip" class="save-tip" :class="saveTip.type">
              {{ saveTip.msg }}
            </div>
          </transition>

          <!-- Logout at bottom -->
          <div class="drawer-spacer"></div>
          <div class="drawer-divider"></div>
          <div style="padding:0 20px;">
            <button class="drawer-logout-btn" @click="handleLogout">
              <svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor"
                   stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                <path d="M9 21H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h4"/>
                <polyline points="16 17 21 12 16 7"/>
                <line x1="21" y1="12" x2="9" y2="12"/>
              </svg>
              退出登录
            </button>
          </div>

        </div>
      </div>
    </transition>
  </div>
</template>

<script setup lang="ts">
import { computed, ref } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useAuth } from '../composables/useAuth'
import http from '../api/http'

const router = useRouter()
const route  = useRoute()
const { user, clearAuth, setAuth } = useAuth()

// ── display ──────────────────────────────────
const avatarChar  = computed(() => (user.value?.nickname || user.value?.username || '?')[0].toUpperCase())
const displayName = computed(() => user.value?.nickname || user.value?.username || '')
const todayStr    = computed(() =>
  new Date().toLocaleDateString('zh-CN', { year: 'numeric', month: 'long', day: 'numeric' })
)

const PAGE_META: Record<string, { title: string; sub: string }> = {
  '/dashboard': { title: '健康看板',  sub: '今日数据概览' },
  '/assess':    { title: '健康评估',  sub: '档案管理 · BMI · AI评分' },
  '/diet':      { title: '饮食管理',  sub: '每日饮食记录与营养分析' },
  '/exercise':  { title: '运动管理',  sub: '项目记录 · 步数 · 消耗' },
  '/sleep':     { title: '睡眠管理',  sub: '睡眠时长 · 质量评估 · AI建议' },
  '/habit':     { title: '习惯管理',  sub: '打卡 · 连续天数 · 完成率' },
  '/chat':      { title: '智能问答',  sub: '多轮对话 · 上下文关联 · 健康咨询' },
}
const pageTitle = computed(() => PAGE_META[route.path]?.title || 'HealthAI')
const pageSub   = computed(() => PAGE_META[route.path]?.sub   || '')

// ── profile drawer ────────────────────────────
const profileOpen = ref(false)

interface EditForm { nickname: string; email: string; password: string }
const editForm = ref<EditForm>({ nickname: '', email: '', password: '' })
const saving   = ref(false)
const saveTip  = ref<{ type: 'success' | 'error'; msg: string } | null>(null)

const openProfile = () => {
  editForm.value = {
    nickname: user.value?.nickname ?? '',
    email:    user.value?.email    ?? '',
    password: '',
  }
  saveTip.value  = null
  profileOpen.value = true
}

const saveProfile = async () => {
  saving.value  = true
  saveTip.value = null
  try {
    const payload: Record<string, any> = {
      id: user.value?.id,
      nickname: editForm.value.nickname,
      email:    editForm.value.email,
    }
    if (editForm.value.password.trim()) {
      payload.password = editForm.value.password
    }

    // PUT /api/v1/users/profile
    const res = await http.put('/v1/users/profile', payload)
    const api  = res.data

    if (api.code !== 200) {
      saveTip.value = { type: 'error', msg: api.message || '保存失败' }
      return
    }

    // Refresh local user store so sidebar name updates immediately
    const token = sessionStorage.getItem('ha_token') ?? ''
    setAuth(token, { ...user.value, nickname: editForm.value.nickname, email: editForm.value.email })

    editForm.value.password = ''
    saveTip.value = { type: 'success', msg: '保存成功 ✓' }
    // Auto-hide tip after 3s
    setTimeout(() => { saveTip.value = null }, 3000)
  } catch (e: any) {
    const msg = e?.response?.data?.message
    saveTip.value = { type: 'error', msg: typeof msg === 'string' ? msg : '网络错误，请重试' }
  } finally {
    saving.value = false
  }
}

// ── logout ────────────────────────────────────
const handleLogout = () => {
  clearAuth()
  router.push('/login')
}
</script>

<style scoped>
/* ── Sidebar user row ── */
.sidebar-user {
  padding: 12px 14px;
  border-top: 1px solid var(--border);
  display: flex;
  align-items: center;
  gap: 6px;
}

.user-clickable {
  display: flex;
  align-items: center;
  gap: 10px;
  flex: 1;
  min-width: 0;
  cursor: pointer;
  border-radius: var(--radius-sm);
  padding: 5px 8px;
  margin: -5px -8px;
  transition: background .18s;
}
.user-clickable:hover { background: var(--surfaceH); }
.user-clickable:hover .user-name { color: var(--accent); }

.logout-btn {
  flex-shrink: 0;
  cursor: pointer;
  color: var(--text3);
  display: flex;
  align-items: center;
  justify-content: center;
  width: 30px;
  height: 30px;
  border-radius: 7px;
  border: none;
  background: none;
  transition: color .2s, background .2s;
}
.logout-btn:hover {
  color: var(--danger);
  background: rgba(244, 63, 94, .1);
}

/* ── Drawer overlay ── */
.drawer-mask {
  position: fixed;
  inset: 0;
  background: rgba(0, 0, 0, .55);
  z-index: 600;
  display: flex;
  align-items: stretch;
}

.drawer {
  width: 300px;
  height: 100%;
  background: var(--bg2);
  border-right: 1px solid var(--border);
  display: flex;
  flex-direction: column;
  overflow-y: auto;
  box-shadow: 4px 0 32px rgba(0, 0, 0, .4);
}

/* transition */
.drawer-fade-enter-active, .drawer-fade-leave-active {
  transition: opacity .22s ease;
}
.drawer-fade-enter-active .drawer, .drawer-fade-leave-active .drawer {
  transition: transform .22s ease;
}
.drawer-fade-enter-from, .drawer-fade-leave-to { opacity: 0; }
.drawer-fade-enter-from .drawer, .drawer-fade-leave-to .drawer {
  transform: translateX(-100%);
}

.drawer-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 18px 20px 14px;
  border-bottom: 1px solid var(--border);
  flex-shrink: 0;
}
.drawer-title { font-size: 15px; font-weight: 700; }
.drawer-close {
  background: none; border: none; cursor: pointer;
  color: var(--text3);
  display: flex; align-items: center;
  padding: 4px; border-radius: 6px;
  transition: color .2s, background .2s;
}
.drawer-close:hover { color: var(--text); background: var(--surface); }

.drawer-hero {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 22px 20px 18px;
  border-bottom: 1px solid var(--border);
}
.drawer-avatar {
  width: 64px; height: 64px; border-radius: 50%;
  background: linear-gradient(135deg, var(--accent3), var(--accent2));
  display: flex; align-items: center; justify-content: center;
  font-size: 26px; font-weight: 700;
  margin-bottom: 10px;
  box-shadow: 0 4px 16px rgba(0, 0, 0, .3);
}
.drawer-hero-name { font-size: 16px; font-weight: 700; }
.drawer-hero-uid  { font-size: 11px; color: var(--text3); margin-top: 3px; }

.drawer-section-label {
  font-size: 10px; font-weight: 700;
  color: var(--text3); letter-spacing: .1em;
  text-transform: uppercase;
  padding: 14px 20px 6px;
}

.info-row {
  display: flex; align-items: center;
  justify-content: space-between;
  padding: 7px 20px;
  font-size: 12.5px;
}
.info-k { color: var(--text3); }
.info-v { color: var(--text); font-weight: 500; }

.badge {
  display: inline-flex; align-items: center;
  padding: 2px 8px; border-radius: 20px;
  font-size: 10.5px; font-weight: 600;
}
.badge-blue  { background: rgba(0,184,255,.12); color: var(--accent2); }
.badge-green { background: rgba(0,229,160,.12); color: var(--accent); }

.d-form-group { padding: 0 20px; margin-bottom: 12px; }

.save-tip {
  margin: 10px 20px 0;
  font-size: 12px;
  padding: 8px 12px;
  border-radius: 6px;
  text-align: center;
}
.save-tip.success { background: rgba(0,229,160,.1); color: var(--accent); }
.save-tip.error   { background: rgba(244,63,94,.1);  color: var(--danger); }

.tip-fade-enter-active, .tip-fade-leave-active { transition: opacity .2s; }
.tip-fade-enter-from, .tip-fade-leave-to { opacity: 0; }

.drawer-spacer { flex: 1; min-height: 24px; }

.drawer-divider { margin: 0 20px 14px; border-top: 1px solid var(--border); }

.drawer-logout-btn {
  display: flex; align-items: center; gap: 8px;
  width: 100%;
  background: none;
  border: 1px solid rgba(244, 63, 94, .25);
  border-radius: var(--radius-sm);
  color: var(--danger);
  cursor: pointer;
  font-size: 13px; font-weight: 600;
  font-family: inherit;
  padding: 10px 16px;
  transition: background .2s, border-color .2s;
}
.drawer-logout-btn:hover {
  background: rgba(244, 63, 94, .08);
  border-color: rgba(244, 63, 94, .5);
}
</style>