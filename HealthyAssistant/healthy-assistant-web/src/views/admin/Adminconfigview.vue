<template>
    <div>
      <div v-if="loading" class="empty-tip">⏳ 加载中…</div>
  
      <div v-else class="config-grid">
        <div
          v-for="cfg in configs" :key="cfg.configKey"
          class="card config-card"
          :class="{ editing: editKey === cfg.configKey }"
        >
          <!-- 头部：key名 + 类型标签 -->
          <div class="cfg-header">
            <span class="cfg-key">{{ cfg.configKey }}</span>
            <span class="cfg-tag" :class="tagClass(cfg.configKey)">{{ tagLabel(cfg.configKey) }}</span>
          </div>
  
          <!-- 描述 -->
          <p class="cfg-desc">{{ cfg.description || '暂无说明' }}</p>
  
          <!-- 当前值展示 / 编辑区 -->
          <div v-if="editKey !== cfg.configKey" class="cfg-value-wrap">
            <pre class="cfg-value">{{ cfg.configValue }}</pre>
            <button class="act-btn act-edit" @click="startEdit(cfg)">✏️ 编辑</button>
          </div>
  
          <div v-else class="cfg-edit-wrap">
            <textarea
              class="form-input cfg-textarea"
              v-model="editValue"
              :rows="isPrompt(cfg.configKey) ? 8 : 2"
              placeholder="输入新的配置值…"
            ></textarea>
            <div class="edit-desc-label">说明（可选）</div>
            <input class="form-input cfg-desc-input" v-model="editDesc" placeholder="更新说明…" />
            <div class="cfg-edit-actions">
              <button class="btn btn-primary" @click="saveConfig(cfg)" :disabled="saving">
                {{ saving ? '保存中…' : '保 存' }}
              </button>
              <button class="btn btn-ghost" @click="cancelEdit">取 消</button>
            </div>
          </div>
  
          <!-- 最后更新信息 -->
          <div class="cfg-meta">
            最后更新：{{ cfg.updatedAt ? cfg.updatedAt.replace('T',' ').slice(0,16) : '—' }}
          </div>
        </div>
      </div>
  
      <!-- Toast -->
      <div v-if="toast" class="toast" :class="toastType">{{ toast }}</div>
    </div>
  </template>
  
  <script setup lang="ts">
  import { ref, onMounted } from 'vue'
  import {
    getAdminConfigsApi, updateAdminConfigApi,
    type SysConfig,
  } from '../../api/admin'
  
  const configs  = ref<SysConfig[]>([])
  const loading  = ref(true)
  const saving   = ref(false)
  const editKey  = ref<string | null>(null)
  const editValue = ref('')
  const editDesc  = ref('')
  const toast     = ref('')
  const toastType = ref<'success'|'error'>('success')
  
  const showToast = (msg: string, type: 'success'|'error' = 'success') => {
    toast.value = msg; toastType.value = type
    setTimeout(() => { toast.value = '' }, 3000)
  }
  
  const isPrompt = (key: string) => key.startsWith('ai_prompt')
  
  const tagLabel = (key: string) => {
    if (key.startsWith('ai_prompt')) return 'AI Prompt'
    if (key.startsWith('habit'))    return '预设库'
    return '系统参数'
  }
  const tagClass = (key: string) => {
    if (key.startsWith('ai_prompt')) return 'tag-ai'
    if (key.startsWith('habit'))    return 'tag-habit'
    return 'tag-sys'
  }
  
  const startEdit = (cfg: SysConfig) => {
    editKey.value   = cfg.configKey
    editValue.value = cfg.configValue
    editDesc.value  = cfg.description || ''
  }
  const cancelEdit = () => { editKey.value = null }
  
  const saveConfig = async (cfg: SysConfig) => {
    if (!editValue.value.trim()) {
      showToast('配置值不能为空', 'error'); return
    }
    saving.value = true
    try {
      await updateAdminConfigApi(cfg.configKey, editValue.value.trim(), editDesc.value.trim() || undefined)
      cfg.configValue = editValue.value.trim()
      if (editDesc.value.trim()) cfg.description = editDesc.value.trim()
      cfg.updatedAt   = new Date().toISOString()
      editKey.value   = null
      showToast('配置已保存')
    } catch (e: any) {
      showToast(e?.response?.data?.message || '保存失败', 'error')
    } finally {
      saving.value = false
    }
  }
  
  onMounted(async () => {
    try {
      configs.value = (await getAdminConfigsApi()).data.data ?? []
    } catch {
      showToast('加载配置失败', 'error')
    } finally {
      loading.value = false
    }
  })
  </script>
  
  <style scoped>
  .empty-tip { text-align: center; padding: 32px 0; color: var(--text3); font-size: 13px; }
  
  .config-grid {
    display: grid;
    grid-template-columns: repeat(auto-fill, minmax(420px, 1fr));
    gap: 14px;
  }
  
  .config-card { padding: 16px 18px; border-radius: 10px; transition: border-color .2s; }
  .config-card.editing { border-color: #818cf8 !important; }
  
  .cfg-header { display: flex; align-items: center; justify-content: space-between; margin-bottom: 6px; }
  .cfg-key    { font-size: 13px; font-weight: 700; color: var(--text1, #e8eaf0); font-family: monospace; }
  
  .cfg-tag  { padding: 2px 8px; border-radius: 20px; font-size: 10px; font-weight: 600; }
  .tag-ai   { background: rgba(99,102,241,.15); color: #818cf8; }
  .tag-habit{ background: rgba(0,229,160,.12); color: #00e5a0; }
  .tag-sys  { background: rgba(255,255,255,.06); color: var(--text3); }
  
  .cfg-desc { font-size: 11.5px; color: var(--text3); margin: 0 0 10px; line-height: 1.5; }
  
  .cfg-value-wrap { display: flex; align-items: flex-start; gap: 10px; }
  .cfg-value {
    flex: 1; font-size: 11.5px; color: var(--text2);
    background: rgba(0,0,0,.2); border-radius: 6px;
    padding: 8px 10px; margin: 0;
    overflow: hidden; white-space: pre-wrap; word-break: break-all;
    max-height: 80px; overflow-y: auto;
    font-family: 'Menlo', 'Courier New', monospace; line-height: 1.5;
  }
  .act-btn { padding: 5px 12px; border-radius: 6px; border: none; cursor: pointer; font-size: 12px; }
  .act-edit { background: rgba(99,102,241,.12); color: #818cf8; flex-shrink: 0; }
  .act-edit:hover { background: rgba(99,102,241,.22); }
  
  .cfg-edit-wrap { display: flex; flex-direction: column; gap: 8px; }
  .cfg-textarea  { resize: vertical; font-family: 'Menlo', 'Courier New', monospace; font-size: 12px; line-height: 1.6; }
  .edit-desc-label { font-size: 11px; color: var(--text3); }
  .cfg-desc-input { font-size: 12px; }
  .cfg-edit-actions { display: flex; gap: 8px; }
  
  .cfg-meta { font-size: 10.5px; color: var(--text3); margin-top: 10px; }
  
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