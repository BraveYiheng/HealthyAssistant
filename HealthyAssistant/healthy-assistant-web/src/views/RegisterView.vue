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
          <input class="form-input" v-model="form.username" type="text" placeholder="设置用户名" />
        </div>
        <div class="form-group">
          <label class="form-label">邮箱</label>
          <input class="form-input" v-model="form.email" type="email" placeholder="your@email.com" />
        </div>
        <div class="form-group">
          <label class="form-label">昵称（可选）</label>
          <input class="form-input" v-model="form.nickname" type="text" placeholder="在系统中显示的昵称" />
        </div>
        <div class="form-group">
          <label class="form-label">密码</label>
          <input class="form-input" v-model="form.password" type="password" placeholder="至少 8 位字符" />
        </div>
        <div class="form-group">
          <label class="form-label">确认密码</label>
          <input class="form-input" v-model="form.confirmPassword" type="password" placeholder="再次输入密码" />
        </div>

        <button class="auth-submit-btn" type="submit" :disabled="loading">
          {{ loading ? '注册中...' : '注 册' }}
        </button>
      </form>
    </div>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { registerApi } from '../api/auth'

const router = useRouter()

const form = reactive({
  username: '',
  email: '',
  nickname: '',
  password: '',
  confirmPassword: '',
})

const loading = ref(false)

const handleSubmit = async () => {
  if (!form.username || !form.email || !form.password || !form.confirmPassword) {
    alert('请填写完整信息')
    return
  }
  if (form.password !== form.confirmPassword) {
    alert('两次输入的密码不一致')
    return
  }
  if (form.password.length < 8) {
    alert('密码长度至少8位')
    return
  }

  loading.value = true
  try {
    const { username, email, nickname, password } = form
    const resp = await registerApi({ username, email, nickname, password })
    const api = resp.data
    if (api.code !== 200) {
      alert(api.message || '注册失败，请稍后再试')
      return
    }
    alert('注册成功，请使用新账号登录')
    router.push('/login')
  } catch (e: any) {
    alert(e?.response?.data?.message || '注册失败，请稍后再试')
  } finally {
    loading.value = false
  }
}
</script>


