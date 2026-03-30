<template>
  <div class="grid-31" style="height:calc(100vh - 120px);align-items:stretch;overflow:hidden;grid-template-columns:220px 1fr;">

    <!-- ── 左栏：会话列表 + 快捷问题 ── -->
    <div style="display:flex;flex-direction:column;gap:10px;overflow-y:auto;min-width:0;height:100%;">

      <div class="card" style="flex:none;">
        <div class="card-title" style="justify-content:space-between;">
          💬 对话列表
          <button class="btn btn-ghost btn-sm" @click="createSession" :disabled="sessionCreating">
            {{ sessionCreating ? '...' : '+ 新建' }}
          </button>
        </div>

        <div v-if="sessionsLoading"
             style="font-size:12px;color:var(--text3);padding:8px 0;text-align:center;">
          ⏳ 加载中...
        </div>
        <div v-else-if="sessions.length === 0"
             style="font-size:12px;color:var(--text3);padding:8px 0;text-align:center;">
          暂无对话，点击「+ 新建」开始
        </div>
        <div v-else style="display:flex;flex-direction:column;gap:6px;">
          <div
            v-for="s in sessions" :key="s.sessionId"
            class="session-item" :class="{ active: currentSessionId === s.sessionId }"
            @click="switchSession(s.sessionId)"
          >
            <div style="display:flex;align-items:center;gap:4px;">
              <span class="session-title">{{ s.title }}</span>
              <span class="session-del" title="删除对话" @click.stop="deleteSession(s)">✕</span>
            </div>
            <div style="font-size:10.5px;color:var(--text3);margin-top:2px;">
              {{ s.latestTime }}
            </div>
          </div>
        </div>
      </div>

      <div class="card" style="flex:none;">
        <div class="card-title">⚡ 快捷问题</div>
        <div style="display:flex;flex-direction:column;gap:5px;">
          <div v-for="q in quickQuestions" :key="q" class="quick-btn" @click="sendQuick(q)">
            {{ q }}
          </div>
        </div>
      </div>
    </div>

    <!-- ── 右栏：聊天区域 ── -->
    <div class="card" style="display:flex;flex-direction:column;height:100%;min-width:0;min-height:0;overflow:hidden;">
      <div class="card-title" style="flex-shrink:0;justify-content:space-between;">
        🤖 HealthAI 助手
        <div style="display:flex;align-items:center;gap:8px;">
          <span v-if="aiTyping" style="font-size:11px;color:var(--accent);">✨ 正在思考...</span>
          <div class="badge badge-green">● 在线</div>
        </div>
      </div>

      <!-- 消息列表 -->
      <div class="chat-wrap" ref="chatWrap">

        <!-- 无会话引导 -->
        <div v-if="!currentSessionId" class="chat-empty">
          <div style="font-size:36px;margin-bottom:12px;">🌿</div>
          <div style="font-size:14px;font-weight:600;color:var(--text2);">欢迎使用 HealthAI</div>
          <div style="font-size:12px;color:var(--text3);margin-top:6px;">
            新建对话或选择历史会话开始聊天
          </div>
          <button class="btn btn-primary" style="margin-top:16px;" @click="createSession">
            开始新对话
          </button>
        </div>

        <!-- 历史加载中 -->
        <div v-else-if="historyLoading"
             style="text-align:center;padding:20px;font-size:12px;color:var(--text3);">
          ⏳ 加载历史消息...
        </div>

        <template v-else>
          <div v-for="(msg, i) in messages" :key="msg.id ?? i"
               class="chat-msg" :class="msg.role">
            <div class="chat-avatar" :class="{ ai: msg.role === 'assistant' }">
              {{ msg.role === 'assistant' ? '🌿' : userInitial }}
            </div>
            <div>
              <div class="chat-bubble" v-if="msg.role === 'assistant'"
                   v-html="formatContent(msg.content)"></div>
              <div class="chat-bubble" v-else>{{ msg.content }}</div>
              <div class="chat-time">{{ msg.time }}</div>
            </div>
          </div>

          <!-- 打字动画 -->
          <div v-if="aiTyping" class="chat-msg assistant">
            <div class="chat-avatar ai">🌿</div>
            <div class="chat-bubble typing-indicator">
              <span></span><span></span><span></span>
            </div>
          </div>
        </template>
      </div>

      <!-- 输入框 -->
      <div class="chat-input-wrap">
        <textarea
          class="input chat-textarea"
          v-model="inputText"
          placeholder="向 HealthAI 提问... (Enter 发送，Shift+Enter 换行)"
          @keydown.enter.exact.prevent="sendMessage"
          :disabled="aiTyping || !currentSessionId"
          rows="1"
          ref="textareaRef"
          @input="autoResize"
        ></textarea>
        <button class="btn btn-primary" @click="sendMessage"
                :disabled="aiTyping || !inputText.trim() || !currentSessionId">
          发送
        </button>
      </div>
      <div v-if="sendError" style="font-size:11.5px;color:var(--danger);margin-top:6px;">
        ⚠ {{ sendError }}
      </div>
    </div>

    <!-- 删除确认弹窗 -->
    <div v-if="deletingSession" class="modal-mask" @click.self="deletingSession = null">
      <div class="modal-box" style="width:300px;text-align:center;">
        <div style="font-size:15px;font-weight:700;margin-bottom:10px;">🗑 删除对话</div>
        <div style="font-size:13px;color:var(--text2);margin-bottom:18px;">
          确定删除「{{ deletingSession.title }}」？<br>
          <span style="font-size:11.5px;color:var(--text3);">删除后无法恢复</span>
        </div>
        <div style="display:flex;gap:8px;justify-content:center;">
          <button class="btn btn-primary" style="background:var(--danger);border-color:var(--danger);"
                  @click="confirmDelete" :disabled="deleting">
            {{ deleting ? '删除中...' : '确定删除' }}
          </button>
          <button class="btn btn-ghost" @click="deletingSession = null">取消</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, nextTick } from 'vue'
import { useAuth } from '../composables/useAuth'
import {
  getSessionsApi, newSessionApi, deleteSessionApi,
  getHistoryApi, sendMessageApi,
  type ChatSessionVo, type ChatMessageVo,
} from '../api/chat'

const { user } = useAuth()
const userInitial = computed(() =>
  (user.value?.nickname || user.value?.username || '?')[0].toUpperCase()
)

// ── 状态 ──────────────────────────────────────────────────────────────────────
const sessions         = ref<ChatSessionVo[]>([])
const sessionsLoading  = ref(false)
const sessionCreating  = ref(false)
const currentSessionId = ref<number | null>(null)
const messages         = ref<ChatMessageVo[]>([])
const historyLoading   = ref(false)
const inputText        = ref('')
const aiTyping         = ref(false)
const sendError        = ref('')
const chatWrap         = ref<HTMLElement>()
const textareaRef      = ref<HTMLTextAreaElement>()
const deletingSession  = ref<ChatSessionVo | null>(null)
const deleting         = ref(false)

const quickQuestions = [
  '我今天的饮食怎么样？',
  '帮我生成本周运动计划',
  '分析我近期的睡眠情况',
  '我距离目标体重还需要多久？',
  '分析一下我近期的整体健康状况',
]

// ── 工具 ──────────────────────────────────────────────────────────────────────
const scrollToBottom = async () => {
  await nextTick()
  if (chatWrap.value) chatWrap.value.scrollTop = chatWrap.value.scrollHeight
}

const autoResize = () => {
  const el = textareaRef.value
  if (!el) return
  el.style.height = 'auto'
  el.style.height = Math.min(el.scrollHeight, 120) + 'px'
}

// AI 回复：换行转 <br>，保留已有 HTML 标签
const formatContent = (content: string) => {
  if (!content) return ''
  if (/<[a-z][\s\S]*>/i.test(content)) return content   // 已含 HTML 直接用
  return content.replace(/\n/g, '<br>')
}

// ── 会话列表 ──────────────────────────────────────────────────────────────────
const loadSessions = async (keepCurrent = false) => {
  sessionsLoading.value = true
  try {
    sessions.value = (await getSessionsApi()).data.data ?? []
    // 首次加载自动选中第一个
    if (!keepCurrent && sessions.value.length > 0 && !currentSessionId.value) {
      await switchSession(sessions.value[0].sessionId)
    }
  } catch (e) {
    console.error('[Chat] 会话列表加载失败:', e)
  } finally {
    sessionsLoading.value = false
  }
}

// ── 新建会话 ──────────────────────────────────────────────────────────────────
const createSession = async () => {
  sessionCreating.value = true
  try {
    const res = (await newSessionApi()).data.data
    if (!res?.sessionId) return
    // 切换到新会话
    currentSessionId.value = res.sessionId
    messages.value = []
    // 先插入占位会话
    sessions.value.unshift({
      sessionId:    res.sessionId,
      title:        '新对话',
      latestTime:   new Date().toLocaleString('zh-CN', { hour12: false }).slice(0, 16),
      messageCount: 0,
    })
    // 发送触发性问候，让 AI 基于真实健康数据做自我介绍
    await scrollToBottom()
    aiTyping.value = true
    try {
      const greet = await sendMessageApi(res.sessionId,
        '你好，请根据我的真实健康数据做一个简短的个人健康概况总结，并告诉我你可以帮助我什么。')
      if (greet?.data?.data) messages.value.push(greet.data.data)
      loadSessions(true)
    } catch { /* 静默失败 */ } finally {
      aiTyping.value = false
      await scrollToBottom()
    }
  } catch (e) {
    console.error('[Chat] 新建会话失败:', e)
  } finally {
    sessionCreating.value = false
  }
}

// ── 切换会话 ──────────────────────────────────────────────────────────────────
const switchSession = async (sessionId: number) => {
  if (currentSessionId.value === sessionId && messages.value.length > 0) return
  currentSessionId.value = sessionId
  messages.value = []
  historyLoading.value = true
  try {
    messages.value = (await getHistoryApi(sessionId)).data.data ?? []
    await scrollToBottom()
  } catch (e) {
    console.error('[Chat] 历史消息加载失败:', e)
  } finally {
    historyLoading.value = false
  }
}

// ── 删除会话 ──────────────────────────────────────────────────────────────────
const deleteSession = (s: ChatSessionVo) => {
  deletingSession.value = s
}

const confirmDelete = async () => {
  if (!deletingSession.value) return
  deleting.value = true
  const sid = deletingSession.value.sessionId
  try {
    await deleteSessionApi(sid)
    sessions.value = sessions.value.filter(s => s.sessionId !== sid)
    // 若删除的是当前会话，切换到第一个或清空
    if (currentSessionId.value === sid) {
      if (sessions.value.length > 0) {
        await switchSession(sessions.value[0].sessionId)
      } else {
        currentSessionId.value = null
        messages.value = []
      }
    }
    deletingSession.value = null
  } catch (e) {
    console.error('[Chat] 删除失败:', e)
  } finally {
    deleting.value = false
  }
}

// ── 发送消息 ──────────────────────────────────────────────────────────────────
const sendMessage = async () => {
  const text = inputText.value.trim()
  if (!text || aiTyping.value || !currentSessionId.value) return
  sendError.value = ''

  // 本地立即显示用户消息
  messages.value.push({
    id:      Date.now(),
    role:    'user',
    content: text,
    time:    new Date().toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit' }),
  })
  inputText.value = ''
  if (textareaRef.value) textareaRef.value.style.height = 'auto'
  await scrollToBottom()

  aiTyping.value = true
  try {
    const aiReply = (await sendMessageApi(currentSessionId.value, text)).data.data
    if (aiReply) {
      messages.value.push(aiReply)
      loadSessions(true)
    }
  } catch (e: any) {
    const code = e?.response?.data?.code
    const msg  = e?.response?.data?.message
    if (code === 429) {
      // 次数用完：用户消息保留，AI 气泡显示固定提示
      messages.value.push({
        id: Date.now(),
        role: 'assistant',
        content: '🌙 今日 AI 对话次数已用完，请明天再来～',
        time: new Date().toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit' }),
      })
    } else {
      // AI 调用失败（网络/模型问题）：不算次数，提示重试
      sendError.value = msg || 'AI 回复失败，请稍后重试'
      setTimeout(() => { sendError.value = '' }, 5000)
    }
  } finally {
    aiTyping.value = false
    await scrollToBottom()
  }
}

const sendQuick = (q: string) => {
  if (!currentSessionId.value) {
    createSession().then(() => {
      inputText.value = q
      nextTick(() => sendMessage())
    })
    return
  }
  inputText.value = q
  sendMessage()
}

// ── 初始化 ────────────────────────────────────────────────────────────────────
onMounted(() => loadSessions())
</script>

<style scoped>
.session-item {
  padding: 8px 10px; border-radius: 6px; cursor: pointer;
  background: var(--surface); border: 1px solid transparent; transition: all .15s;
}
.session-item:hover  { background: var(--surfaceH); }
.session-item.active {
  background: rgba(0,229,160,.08);
  border-color: rgba(0,229,160,.2);
  color: var(--accent);
}
.session-title {
  font-weight: 600; font-size: 12.5px; flex: 1;
  white-space: nowrap; overflow: hidden; text-overflow: ellipsis;
}
.session-del {
  font-size: 11px; color: var(--text3); flex-shrink: 0;
  padding: 1px 4px; border-radius: 3px;
  opacity: 0; transition: opacity .15s, color .15s;
}
.session-item:hover .session-del { opacity: 1; }
.session-del:hover { color: var(--danger); }

.quick-btn {
  padding: 8px 10px; font-size: 12px; cursor: pointer;
  background: var(--surface); border: 1px solid var(--border);
  border-radius: 6px; color: var(--text2); transition: all .15s; font-family: inherit;
}
.quick-btn:hover { background: var(--surfaceH); border-color: var(--accent); color: var(--accent); }

.chat-wrap {
  flex: 1; overflow-y: auto; display: flex; flex-direction: column;
  gap: 12px; padding: 4px 0; min-height: 0;
}
.chat-empty {
  flex: 1; display: flex; flex-direction: column;
  align-items: center; justify-content: center; padding: 40px 0;
}

.chat-msg { display: flex; gap: 10px; animation: fadeIn .2s ease; }
.chat-msg.user { flex-direction: row-reverse; }

.chat-avatar {
  width: 30px; height: 30px; border-radius: 50%;
  background: var(--accent3); flex-shrink: 0;
  display: flex; align-items: center; justify-content: center;
  font-size: 13px; font-weight: 700; color: var(--text);
}
.chat-avatar.ai { background: linear-gradient(135deg,var(--accent),var(--accent2)); color: #000; }

.chat-bubble {
  max-width: 75%; padding: 10px 14px; border-radius: 12px;
  font-size: 13px; line-height: 1.75; color: var(--text);
  background: var(--surface); border: 1px solid var(--border);
  word-break: break-word;
}
.chat-msg.user .chat-bubble {
  background: linear-gradient(135deg,rgba(0,229,160,.15),rgba(0,184,255,.1));
  border-color: rgba(0,229,160,.2);
}
.chat-time { font-size: 10px; color: var(--text3); margin-top: 4px; }
.chat-msg.user .chat-time { text-align: right; }

.chat-input-wrap { display: flex; gap: 8px; margin-top: 14px; flex-shrink: 0; align-items: flex-end; }
.chat-textarea { flex: 1; resize: none; overflow-y: hidden; line-height: 1.5; padding-top: 9px; padding-bottom: 9px; }

.badge { display: inline-flex; align-items: center; padding: 3px 8px; border-radius: 20px; font-size: 10.5px; font-weight: 600; }
.badge-green { background: rgba(0,229,160,.12); color: var(--accent); }

/* 打字动画 */
.typing-indicator { display: flex; align-items: center; gap: 4px; padding: 12px 16px !important; }
.typing-indicator span { width: 7px; height: 7px; border-radius: 50%; background: var(--text3); animation: bounce 1.2s ease infinite; }
.typing-indicator span:nth-child(2) { animation-delay: .2s; }
.typing-indicator span:nth-child(3) { animation-delay: .4s; }

/* 弹窗 */
.modal-mask { position: fixed; inset: 0; background: rgba(0,0,0,.6); display: flex; align-items: center; justify-content: center; z-index: 1000; }
.modal-box  { background: var(--bg2); border: 1px solid var(--border); border-radius: var(--radius); padding: 24px; }

@keyframes bounce { 0%,60%,100% { transform: translateY(0); } 30% { transform: translateY(-6px); } }
@keyframes fadeIn { from { opacity:0; transform:translateY(8px); } to { opacity:1; transform:none; } }
</style>