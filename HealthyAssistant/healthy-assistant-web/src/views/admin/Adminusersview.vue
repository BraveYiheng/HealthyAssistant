<template>
    <div>
      <!-- ── 搜索栏 ── -->
      <div class="card" style="margin-bottom:16px;">
        <div style="display:flex;align-items:center;gap:12px;flex-wrap:wrap;">
          <input
            class="form-input search-input"
            v-model="keyword"
            placeholder="🔍 搜索用户名 / 昵称 / 邮箱"
            @keyup.enter="loadUsers"
          />
          <button class="btn btn-primary" @click="loadUsers" :disabled="loading">
            {{ loading ? '查询中…' : '查 询' }}
          </button>
          <button class="btn btn-ghost" @click="keyword=''; loadUsers()">重 置</button>
          <span class="total-tip">共 {{ users.length }} 条</span>
        </div>
      </div>
  
      <!-- ── 用户表格 ── -->
      <div class="card">
        <div v-if="loading" class="empty-tip">⏳ 加载中…</div>
        <div v-else-if="users.length === 0" class="empty-tip">暂无用户数据</div>
        <table v-else class="user-table">
          <thead>
            <tr>
              <th>ID</th>
              <th>用户名</th>
              <th>昵称</th>
              <th>邮箱</th>
              <th>角色</th>
              <th>状态</th>
              <th>登录失败</th>
              <th>最后登录</th>
              <th>注册时间</th>
              <th>操作</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="u in users" :key="u.id">
              <td class="td-id">{{ u.id }}</td>
              <td class="td-bold">{{ u.username }}</td>
              <td>{{ u.nickname || '—' }}</td>
              <td class="td-mute">{{ u.email || '—' }}</td>
              <td>
                <span :class="u.role === 1 ? 'badge-admin' : 'badge-user'">
                  {{ u.role === 1 ? '管理员' : '普通用户' }}
                </span>
              </td>
              <td>
                <span :class="u.status === 1 ? 'badge-ok' : 'badge-dis'">
                  {{ u.status === 1 ? '正常' : '已禁用' }}
                </span>
              </td>
              <td :class="(u.loginFailCount || 0) >= 3 ? 'td-warn' : ''">
                {{ u.loginFailCount || 0 }}
              </td>
              <td class="td-mute">{{ fmtTime(u.lastLoginAt) }}</td>
              <td class="td-mute">{{ fmtTime(u.createdAt) }}</td>
              <td>
                <div class="action-group">
                  <!-- 启用 / 禁用 -->
                  <button
                    v-if="u.status === 1"
                    class="act-btn act-danger"
                    @click="toggleStatus(u, 0)"
                    :disabled="actionLoading === u.id"
                  >禁用</button>
                  <button
                    v-else
                    class="act-btn act-ok"
                    @click="toggleStatus(u, 1)"
                    :disabled="actionLoading === u.id"
                  >启用</button>
  
                  <!-- 重置角色 -->
                  <button
                    v-if="u.role === 0"
                    class="act-btn act-admin"
                    @click="toggleRole(u, 1)"
                    :disabled="actionLoading === u.id"
                  >提升管理员</button>
                  <button
                    v-else
                    class="act-btn act-plain"
                    @click="toggleRole(u, 0)"
                    :disabled="actionLoading === u.id"
                  >降为用户</button>

                  <!-- 重置密码 -->
                  <button
                    class="act-btn act-pwd"
                    @click="openResetPwd(u)"
                    :disabled="actionLoading === u.id"
                  >重置密码</button>
                </div>
              </td>
            </tr>
          </tbody>
        </table>
      </div>
  
      <!-- 重置密码弹窗 -->
      <div v-if="pwdModal.show" class="modal-mask" @click.self="closePwdModal">
        <div class="modal-box">
          <div class="modal-title">🔑 重置密码</div>
          <div class="modal-sub">用户：<b>{{ pwdModal.username }}</b></div>
          <div class="field-group">
            <label class="field-label">新密码（至少6位）</label>
            <input
              class="field-input"
              type="password"
              v-model="pwdModal.newPwd"
              placeholder="请输入新密码"
              @keyup.enter="confirmResetPwd"
            />
          </div>
          <div v-if="pwdModal.error" class="modal-error">{{ pwdModal.error }}</div>
          <div class="modal-actions">
            <button class="btn btn-primary" @click="confirmResetPwd" :disabled="pwdModal.loading">
              {{ pwdModal.loading ? '重置中…' : '确认重置' }}
            </button>
            <button class="btn btn-ghost" @click="closePwdModal">取消</button>
          </div>
        </div>
      </div>

      <!-- Toast 提示 -->
      <div v-if="toast" class="toast" :class="toastType">{{ toast }}</div>
    </div>
  </template>
  
  <script setup lang="ts">
  import { ref, onMounted } from 'vue'
  import {
    getAdminUsersApi, updateUserStatusApi, updateUserRoleApi, resetUserPasswordApi,
    type UserInfoVo,
  } from '../../api/admin'
  
  const users        = ref<UserInfoVo[]>([])
  const keyword      = ref('')
  const loading      = ref(false)
  const actionLoading = ref<number | null>(null)
  const toast        = ref('')
  const toastType    = ref<'success'|'error'>('success')
  
  const fmtTime = (t: string | null) => {
    if (!t) return '—'
    return t.replace('T', ' ').slice(0, 16)
  }
  
  const showToast = (msg: string, type: 'success'|'error' = 'success') => {
    toast.value = msg
    toastType.value = type
    setTimeout(() => { toast.value = '' }, 3000)
  }
  
  const loadUsers = async () => {
    loading.value = true
    try {
      const res = await getAdminUsersApi(keyword.value.trim() || undefined)
      users.value = res.data.data ?? []
    } catch {
      showToast('加载用户失败', 'error')
    } finally {
      loading.value = false
    }
  }
  
  const toggleStatus = async (u: UserInfoVo, status: 0 | 1) => {
    const action = status === 0 ? '禁用' : '启用'
    if (!confirm(`确认${action}用户「${u.username}」？`)) return
  
    actionLoading.value = u.id
    try {
      await updateUserStatusApi(u.id, status)
      u.status = status
      showToast(`已${action}用户 ${u.username}`)
    } catch (e: any) {
      showToast(e?.response?.data?.message || `${action}失败`, 'error')
    } finally {
      actionLoading.value = null
    }
  }
  
  const toggleRole = async (u: UserInfoVo, role: 0 | 1) => {
    const action = role === 1 ? '提升为管理员' : '降为普通用户'
    if (!confirm(`确认将「${u.username}」${action}？`)) return
  
    actionLoading.value = u.id
    try {
      await updateUserRoleApi(u.id, role)
      u.role = role
      showToast(`已将 ${u.username} ${action}`)
    } catch (e: any) {
      showToast(e?.response?.data?.message || '修改失败', 'error')
    } finally {
      actionLoading.value = null
    }
  }
  
  // ── 重置密码弹窗 ────────────────────────────────────────────────────────────
  const pwdModal = ref({
    show: false,
    userId: 0 as number,
    username: '',
    newPwd: '',
    error: '',
    loading: false,
  })

  const openResetPwd = (u: UserInfoVo) => {
    pwdModal.value = { show: true, userId: u.id, username: u.username, newPwd: '', error: '', loading: false }
  }
  const closePwdModal = () => { pwdModal.value.show = false }

  const confirmResetPwd = async () => {
    pwdModal.value.error = ''
    if (pwdModal.value.newPwd.length < 6) {
      pwdModal.value.error = '密码不能少于6位'; return
    }
    pwdModal.value.loading = true
    try {
      await resetUserPasswordApi(pwdModal.value.userId, pwdModal.value.newPwd)
      closePwdModal()
      showToast(`已重置「${pwdModal.value.username || '用户'}」的密码`)
    } catch (e: any) {
      pwdModal.value.error = e?.response?.data?.message || '重置失败，请重试'
    } finally {
      pwdModal.value.loading = false
    }
  }

  onMounted(loadUsers)
  </script>
  
  <style scoped>
  .search-input { width: 280px; }
  .total-tip    { font-size: 12px; color: var(--text3, #5a6072); margin-left: auto; }
  .empty-tip    { font-size: 13px; color: var(--text3); text-align: center; padding: 32px 0; }
  
  .user-table { width: 100%; border-collapse: collapse; font-size: 12.5px; }
  .user-table th {
    text-align: left; padding: 10px 12px;
    color: var(--text3, #5a6072); font-weight: 600; font-size: 11.5px;
    border-bottom: 1px solid var(--border, rgba(255,255,255,.07));
    white-space: nowrap;
  }
  .user-table td {
    padding: 10px 12px;
    border-bottom: 1px solid var(--border, rgba(255,255,255,.05));
    color: var(--text2, #8b92a5);
    white-space: nowrap;
  }
  .user-table tr:last-child td { border-bottom: none; }
  .user-table tr:hover td { background: rgba(255,255,255,.02); }
  
  .td-id   { color: var(--text3); font-size: 11px; }
  .td-bold { color: var(--text1, #e8eaf0); font-weight: 500; }
  .td-mute { color: var(--text3); font-size: 11.5px; }
  .td-warn { color: #f59e0b; font-weight: 600; }
  
  /* 角色 / 状态徽章 */
  .badge-admin { padding: 2px 8px; border-radius: 12px; font-size: 11px; font-weight: 600; background: rgba(99,102,241,.18); color: #818cf8; }
  .badge-user  { padding: 2px 8px; border-radius: 12px; font-size: 11px; background: rgba(255,255,255,.06); color: var(--text3); }
  .badge-ok    { padding: 2px 8px; border-radius: 12px; font-size: 11px; background: rgba(0,229,160,.15); color: #00e5a0; }
  .badge-dis   { padding: 2px 8px; border-radius: 12px; font-size: 11px; background: rgba(239,68,68,.12); color: #f87171; }
  
  /* 操作按钮 */
  .action-group { display: flex; gap: 6px; flex-wrap: wrap; }
  .act-btn {
    padding: 3px 10px; border-radius: 6px; border: none; cursor: pointer;
    font-size: 11.5px; font-weight: 500; transition: opacity .15s;
  }
  .act-btn:disabled { opacity: .45; cursor: not-allowed; }
  .act-danger { background: rgba(239,68,68,.12); color: #f87171; }
  .act-danger:hover { background: rgba(239,68,68,.22); }
  .act-ok     { background: rgba(0,229,160,.12); color: #00e5a0; }
  .act-ok:hover { background: rgba(0,229,160,.22); }
  .act-admin  { background: rgba(99,102,241,.12); color: #818cf8; }
  .act-admin:hover { background: rgba(99,102,241,.22); }
  .act-plain  { background: rgba(255,255,255,.05); color: var(--text3); }
  .act-plain:hover { background: rgba(255,255,255,.1); }
  .act-pwd    { background: rgba(251,191,36,.1); color: #fbbf24; }
  .act-pwd:hover { background: rgba(251,191,36,.2); }

  /* 弹窗 */
  .modal-mask {
    position: fixed; inset: 0; background: rgba(0,0,0,.6);
    display: flex; align-items: center; justify-content: center; z-index: 1000;
  }
  .modal-box {
    background: var(--bg2, #181c24); border: 1px solid var(--border, rgba(255,255,255,.07));
    border-radius: 12px; padding: 24px 28px; width: 360px;
    display: flex; flex-direction: column; gap: 14px;
  }
  .modal-title { font-size: 15px; font-weight: 700; color: var(--text1, #e8eaf0); }
  .modal-sub   { font-size: 12.5px; color: var(--text3); margin-top: -8px; }
  .field-group { display: flex; flex-direction: column; gap: 6px; }
  .field-label { font-size: 12px; color: var(--text3); }
  .field-input {
    width: 100%; padding: 8px 12px; border-radius: 7px; font-size: 13px;
    background: rgba(0,0,0,.25); border: 1px solid var(--border);
    color: var(--text1); outline: none; box-sizing: border-box;
    transition: border-color .15s;
  }
  .field-input:focus { border-color: #818cf8; }
  .modal-error   { font-size: 12px; color: #f87171; }
  .modal-actions { display: flex; gap: 8px; margin-top: 4px; }
  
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