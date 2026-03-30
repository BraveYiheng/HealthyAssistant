<template>
  <div id="auth-screen">
    <div class="auth-bg-grid"></div>
    <div class="auth-box">
      <div class="auth-logo">
        <div class="auth-logo-icon">🌿</div>
        <h1>HealthAI 健康助手</h1>
      </div>

      <div class="auth-tabs">
        <RouterLink to="/login" class="auth-tab">登录</RouterLink>
        <RouterLink to="/register" class="auth-tab">注册</RouterLink>
      </div>

      <form class="auth-form" @submit.prevent="handleSubmit">
        <div class="form-group">
          <label class="form-label">用户名</label>
          <input class="form-input" v-model="form.username" type="text" placeholder="请输入用户名" />
        </div>
        <div class="form-group">
          <label class="form-label">密码</label>
          <input class="form-input" v-model="form.password" type="password" placeholder="请输入密码" />
        </div>
        <button class="auth-submit-btn" type="submit" :disabled="loading">
          {{ loading ? '登录中...' : '登 录' }}
        </button>
      </form>

      <p class="auth-hint">你可以使用后端 SQL 中的测试账号，如 admin / demo（密码 Test@1234）</p>
    </div>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { loginApi } from '../api/auth'
import { useAuth } from '../composables/useAuth'

const router = useRouter()
const { setAuth } = useAuth()

const form = reactive({
  username: '',
  password: '',
})

const loading = ref(false)

/** 从接口响应或 axios 错误中取出后端返回的 message，与后端 BusinessException 对接 */
function getLoginErrorMessage(e: any): string {
  const msg = e?.response?.data?.message
  if (typeof msg === 'string' && msg.trim()) return msg
  return '登录失败'
}

const handleSubmit = async () => {
  if (!form.username || !form.password) {
    alert('请输入用户名和密码')
    return
  }
  loading.value = true
  try {
    const res = await loginApi({
      username: form.username,
      password: form.password,
    })
    const api = res.data
    if (api.code !== 200) {
      alert(api.message || '登录失败')
      return
    }
    const d = api.data
    setAuth(d.token, {
      id: d.userId,
      username: d.username,
      nickname: d.nickname,
      email: d.email,
      role: d.role,
    })
    // 管理员跳转后台，普通用户跳转 dashboard
    router.push(d.role === 1 ? '/admin' : '/dashboard')
  } catch (e: any) {
    alert(getLoginErrorMessage(e))
  } finally {
    loading.value = false
  }
}
</script>