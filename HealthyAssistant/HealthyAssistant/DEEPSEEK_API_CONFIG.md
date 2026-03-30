# DeepSeek API 配置指南

## 📋 已完成的改造

代码已从 **Gemini API** 切换到 **DeepSeek API**，包括：

1. ✅ `application.yml` - 配置已更新为 DeepSeek 参数
2. ✅ `HealthProfileServiceImpl.java` - API 调用方法已改为 `callDeepSeekApi()`
3. ✅ 日志信息已更新（显示 "DeepSeek 调用成功/失败"）

## 🔧 配置步骤

### 第 1 步：获取 DeepSeek API Key

1. 访问 DeepSeek 官网：https://platform.deepseek.com
2. 注册或登录账户
3. 进入 **API Keys** 管理页面
4. 创建新的 API Key
5. 复制完整的 API Key（示例格式：`sk-xxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxx`）

### 第 2 步：更新配置文件

编辑 `src/main/resources/application.yml`，找到以下部分：

```yaml
#API配置
deepseek:
  api-key: YOUR_DEEPSEEK_API_KEY_HERE   # 替换为你的真实 DeepSeek API Key
  api-url: https://api.deepseek.com/chat/completions
  model: deepseek-chat
```

**替换为你的真实 API Key：**

```yaml
#API配置
deepseek:
  api-key: sk-xxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxx   # 你的真实 API Key
  api-url: https://api.deepseek.com/chat/completions
  model: deepseek-chat
```

### 第 3 步：重启应用

1. 停止当前运行的 Spring Boot 应用
2. 重新启动应用
3. 观察启动日志确认无错误

## ✅ 测试 DeepSeek API

### 测试方法 1：调用健康档案 API

```bash
# 1. 登录获取 token
curl -X POST http://localhost:8080/api/v1/users/login \
  -H "Content-Type: application/json" \
  -d '{"username":"yiheng","password":"123456"}'

# 2. 保存健康档案（会自动触发 AI 评估）
curl -X PUT http://localhost:8080/api/v1/profile \
  -H "Authorization: Bearer YOUR_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "birthDate":"2002-08-20",
    "gender":1,
    "height":179.0,
    "activityLevel":"light",
    "healthGoal":"gain_muscle",
    "targetWeight":63.0
  }'

# 3. 查看响应日志中的信息
# 预期看到：[AI评估] DeepSeek 调用成功 userId=6 score=XX
```

### 测试方法 2：触发 AI 评估接口

```bash
POST http://localhost:8080/api/v1/profile/ai-assess
Authorization: Bearer YOUR_TOKEN
```

## 🔍 故障排查

### 问题 1：API Key 无效

**错误信息：**
```
[AI评估] DeepSeek 调用失败，降级占位。userId=6 err=401 Unauthorized
```

**解决方案：**
- 检查 API Key 是否正确复制（完整性，无多余空格）
- 确认 API Key 未过期
- 确认账户余额充足

### 问题 2：API 请求超时

**错误信息：**
```
[AI评估] DeepSeek 调用失败，降级占位。userId=6 err=Connect timed out
```

**解决方案：**
- 检查网络连接
- 检查是否能访问 `https://api.deepseek.com`
- 检查防火墙设置

### 问题 3：DeepSeek API 返回限流错误

**错误信息：**
```
[AI评估] DeepSeek 调用失败，降级占位。userId=6 err=429 Too Many Requests
```

**解决方案：**
- 减少 API 调用频率
- 检查 DeepSeek 账户的流量限制
- 可在 `callDeepSeekApi()` 方法中添加重试机制

## 📊 DeepSeek 与 Gemini 对比

| 项目 | Gemini | DeepSeek |
|------|--------|----------|
| 模型 | gemini-2.0-flash | deepseek-chat |
| API 端点 | `generativelanguage.googleapis.com` | `api.deepseek.com` |
| 请求格式 | `contents` 格式 | `messages` 格式（OpenAI 兼容） |
| 鉴权方式 | URL 参数 + Key | Bearer Token |
| 响应格式 | `candidates[].content.parts[]` | `choices[].message.content` |
| 免费额度 | 有限制 | 按使用量计费 |

## 🎯 代码变更总结

### 修改的文件

1. **application.yml**
   - 删除了 `gemini.api-key` 配置
   - 添加了 `deepseek.*` 配置（api-key、api-url、model）

2. **HealthProfileServiceImpl.java**
   - 字段变更：`geminiApiKey` → `deepseekApiKey`, `deepseekApiUrl`, `deepseekModel`
   - 方法名变更：`callGeminiApi()` → `callDeepSeekApi()`
   - 请求体格式：Gemini `contents` → DeepSeek `messages`
   - 响应解析：Gemini `candidates[]` → DeepSeek `choices[]`
   - 日志标记：`[Gemini]` → `[DeepSeek]`

### 保持不变的部分

- ✅ 提示词逻辑（同样支持中文）
- ✅ 响应解析流程（SCORE、BADGES、REPORT 格式相同）
- ✅ 数据库操作
- ✅ Service 接口签名
- ✅ Controller 调用方式

## 📚 参考资源

- DeepSeek API 文档：https://api-docs.deepseek.com/
- OpenAI 兼容 API 文档：https://api-docs.deepseek.com/guides/openai_compatible/

## ✨ 后续优化建议

1. 添加 API 请求的重试机制（指数退避）
2. 缓存 AI 评估结果（同一用户同日期不重复调用）
3. 支持多个 AI 模型的选择（配置文件切换）
4. 添加 API 调用的监控和统计
5. 实现优雅降级（缓存失败时使用默认内容）

---

**配置完成？** 重启应用后即可使用 DeepSeek AI 评估功能！ 🚀

