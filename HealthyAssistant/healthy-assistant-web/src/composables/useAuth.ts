import { ref } from 'vue'

const TOKEN_KEY = 'ha_token'  // 存储token的sessionStorage键名
const USER_KEY = 'ha_user'    // 存储用户信息的sessionStorage键名
// 初始化token响应式变量：从sessionStorage读取，没有则为null
const tokenRef = ref<string | null>(sessionStorage.getItem(TOKEN_KEY))
// 初始化user响应式变量：从sessionStorage读取并解析JSON，没有则为null
const userRef = ref<any | null>(
  sessionStorage.getItem(USER_KEY) ? JSON.parse(sessionStorage.getItem(USER_KEY) as string) : null,
)

export function useAuth() {
   // 设置认证信息，保存 token 和用户信息到 sessionStorage（关闭标签页后需重新登录）
  const setAuth = (token: string, user: any) => {
    tokenRef.value = token 
    userRef.value = user 
    sessionStorage.setItem(TOKEN_KEY, token)
    sessionStorage.setItem(USER_KEY, JSON.stringify(user))
    console.log(tokenRef.value, userRef.value)
  }

  // 清除认证信息
  const clearAuth = () => {
    tokenRef.value = null
    userRef.value = null
    sessionStorage.removeItem(TOKEN_KEY)
    sessionStorage.removeItem(USER_KEY)
  }
  // 返回认证信息，包括token和用户信息
  return {
    token: tokenRef,
    user: userRef,
    setAuth,
    clearAuth,
  }
}

