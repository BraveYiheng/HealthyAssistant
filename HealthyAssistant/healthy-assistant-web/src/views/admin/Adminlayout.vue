<template>
    <div class="admin-shell">
  
      <!-- ── 侧边栏 ── -->
      <aside class="admin-aside">
        <div class="aside-brand">
          <span class="brand-icon">🛡️</span>
          <div class="brand-text">
            <span class="brand-title">管理后台</span>
            <span class="brand-sub">HealthAI Admin</span>
          </div>
        </div>
  
        <nav class="aside-nav">
          <RouterLink class="nav-item" to="/admin/users" active-class="active">
            <span class="nav-icon">👥</span>
            <span class="nav-label">用户管理</span>
          </RouterLink>
          <RouterLink class="nav-item" to="/admin/config" active-class="active">
            <span class="nav-icon">⚙️</span>
            <span class="nav-label">系统配置</span>
          </RouterLink>
          <RouterLink class="nav-item" to="/admin/monitor" active-class="active">
            <span class="nav-icon">📊</span>
            <span class="nav-label">数据监控</span>
          </RouterLink>
        </nav>
  
        <div class="aside-footer">
          <button class="switch-btn" @click="handleSwitch">
            <span>←</span> 切换到用户端
          </button>
          <button class="logout-btn" @click="handleLogout">退出登录</button>
        </div>
      </aside>
  
      <!-- ── 主内容区 ── -->
      <div class="admin-body">
        <header class="admin-topbar">
          <h2 class="topbar-title">{{ currentTitle }}</h2>
          <div class="topbar-right">
            <span class="admin-badge">ADMIN</span>
            <span class="topbar-username">{{ user?.nickname || user?.username }}</span>
          </div>
        </header>
  
        <main class="admin-content">
          <RouterView />
        </main>
      </div>
  
    </div>
  </template>
  
  <script setup lang="ts">
  import { computed } from 'vue'
  import { useRoute, useRouter } from 'vue-router'
  import { useAuth } from '../../composables/useAuth'
  
  const route  = useRoute()
  const router = useRouter()
  const { user, clearAuth } = useAuth()
  
  const currentTitle = computed(() => (route.meta.title as string) || '管理后台')
  
  const handleLogout = () => {
    clearAuth()
    router.push('/login')
  }

  const handleSwitch = () => {
    router.push('/dashboard')
  }
  </script>
  
  <style scoped>
  /* ── 整体布局 ── */
  .admin-shell {
    display: flex;
    height: 100vh;
    background: var(--bg, #0f1117);
    font-family: 'PingFang SC', 'Microsoft YaHei', sans-serif;
    overflow: hidden;
  }
  
  /* ── 侧边栏 ── */
  .admin-aside {
    width: 210px;
    flex-shrink: 0;
    display: flex;
    flex-direction: column;
    background: var(--bg2, #181c24);
    border-right: 1px solid var(--border, rgba(255,255,255,.07));
  }
  
  .aside-brand {
    display: flex;
    align-items: center;
    gap: 10px;
    padding: 20px 16px 16px;
    border-bottom: 1px solid var(--border, rgba(255,255,255,.07));
  }
  .brand-icon { font-size: 22px; }
  .brand-text { display: flex; flex-direction: column; }
  .brand-title { font-size: 14px; font-weight: 700; color: var(--text1, #e8eaf0); letter-spacing: .3px; }
  .brand-sub   { font-size: 10px; color: var(--text3, #5a6072); margin-top: 1px; letter-spacing: .5px; }
  
  .aside-nav {
    flex: 1;
    padding: 12px 8px;
    display: flex;
    flex-direction: column;
    gap: 2px;
  }
  
  .nav-item {
    display: flex;
    align-items: center;
    gap: 9px;
    padding: 9px 12px;
    border-radius: 8px;
    font-size: 13px;
    color: var(--text2, #8b92a5);
    text-decoration: none;
    transition: all .16s;
  }
  .nav-item:hover { background: rgba(255,255,255,.05); color: var(--text1, #e8eaf0); }
  .nav-item.active {
    background: rgba(99,102,241,.16);
    color: #818cf8;
    font-weight: 600;
  }
  .nav-icon  { font-size: 15px; }
  .nav-label { font-size: 13px; }
  
  .aside-footer {
    padding: 12px 8px;
    border-top: 1px solid var(--border, rgba(255,255,255,.07));
    display: flex;
    flex-direction: column;
    gap: 6px;
  }
  .switch-btn {
    display: flex;
    align-items: center;
    gap: 6px;
    width: 100%;
    font-size: 12px;
    color: var(--text3, #5a6072);
    background: transparent;
    border: 1px solid rgba(255,255,255,.06);
    padding: 6px 12px;
    border-radius: 6px;
    cursor: pointer;
    transition: color .15s, border-color .15s;
    text-align: left;
  }
  .switch-btn:hover { color: var(--accent, #00e5a0); border-color: rgba(0,229,160,.3); }
  .logout-btn {
    width: 100%;
    padding: 7px 0;
    border-radius: 7px;
    border: 1px solid rgba(239,68,68,.2);
    background: rgba(239,68,68,.08);
    color: #f87171;
    font-size: 12px;
    cursor: pointer;
    transition: background .15s;
  }
  .logout-btn:hover { background: rgba(239,68,68,.18); }
  
  /* ── 主体 ── */
  .admin-body {
    flex: 1;
    display: flex;
    flex-direction: column;
    overflow: hidden;
  }
  
  .admin-topbar {
    height: 54px;
    padding: 0 24px;
    display: flex;
    align-items: center;
    justify-content: space-between;
    border-bottom: 1px solid var(--border, rgba(255,255,255,.07));
    background: var(--bg2, #181c24);
    flex-shrink: 0;
  }
  .topbar-title    { font-size: 15px; font-weight: 600; color: var(--text1, #e8eaf0); }
  .topbar-right    { display: flex; align-items: center; gap: 10px; }
  .admin-badge     {
    font-size: 10px;
    padding: 2px 8px;
    border-radius: 20px;
    background: rgba(99,102,241,.18);
    color: #818cf8;
    font-weight: 700;
    letter-spacing: .8px;
  }
  .topbar-username { font-size: 13px; color: var(--text2, #8b92a5); }
  
  .admin-content {
    flex: 1;
    overflow-y: auto;
    padding: 22px 24px;
  }
  </style>