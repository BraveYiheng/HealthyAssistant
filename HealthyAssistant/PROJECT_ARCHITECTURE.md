# 个性化健康生活助手系统 - Spring Boot 项目架构说明

## 📋 项目概述

本项目是一个基于 **Spring Boot 3.5.11 + MyBatis-Plus + Redis** 的个性化健康生活助手系统后端，与 Vue 3 前端配套。

**学号：** 2022184  
**学生：** 梁毅恒  
**指导教师：** 张俊凯  
**年份：** 2026

---

## 🏗️ 系统架构

### 功能模块（对应前端）

#### 👤 普通用户模块（7个功能）
1. **健康评估** - 档案管理、BMI 计算、AI 综合评分
2. **饮食管理** - 饮食记录、热量分析、AI 建议
3. **运动管理** - 运动记录、运动趋势、AI 计划
4. **睡眠管理** - 睡眠记录、睡眠趋势、AI 改善建议
5. **习惯管理** - 预设习惯、自定义打卡、连续激励
6. **数据看板** - 健康指数趋势、睡眠/运动图表、打卡热力图
7. **智能问答** - 健康知识交互、上下文关联、多轮对话

#### 🔧 管理员模块（3个功能）
1. **用户管理** - 用户列表、账号审计禁用、权限重置
2. **系统配置** - AI Prompt 调优、预设库维护、参数设置
3. **数据监控** - API 调用链、异常登录拦截、活跃度统计、性能指标

---


## 🔌 API 端点总览（仅作参考）

### 用户认证 (`/api/v1/users`)
- `POST /register` - 用户注册
- `POST /login` - 用户登录
- `GET /profile` - 获取用户信息
- `PUT /profile` - 更新用户信息

### 健康评估 (`/api/v1/health`)
- `GET /profile` - 获取健康档案
- `POST /profile` - 创建/更新档案
- `POST /assessment` - AI 综合评估
- `PUT /goal` - 设置健康目标

### 饮食管理 (`/api/v1/diet`)
- `POST /record` - 记录饮食
- `GET /records` - 查询饮食记录
- `GET /calories/{date}` - 日均热量
- `GET /nutrition-analysis` - 营养分析

### 运动管理 (`/api/v1/exercise`)
- `POST /record` - 记录运动
- `GET /records` - 查询运动记录
- `GET /steps/{date}` - 日步数统计
- `GET /plan` - 运动计划建议

### 睡眠管理 (`/api/v1/sleep`)
- `POST /record` - 记录睡眠
- `GET /records` - 查眠记录
- `GET /quality-assessment` - 睡眠质量评估
- `GET /improvement-advice` - 改善建议

### 习惯管理 (`/api/v1/habits`)
- `GET /presets` - 预设习惯库
- `POST /create` - 创建自定义习惯
- `GET /my-habits` - 用户习惯列表
- `POST /check-in` - 习惯打卡
- `GET /heatmap` - 打卡热力图
- `GET /consecutive/{habitId}` - 连续打卡天数

### AI 问答 (`/api/v1/ai`)
- `POST /session/new` - 创建新会话
- `POST /ask` - 用户提问
- `GET /chat-history` - 对话历史
- `GET /knowledge/{topic}` - 知识库查询

### 数据看板 (`/api/v1/dashboard`)
- `GET /health-index-trend` - 健康指数趋势
- `GET /sleep-exercise-chart` - 睡眠/运动图表
- `GET /checkin-heatmap` - 打卡热力图
- `GET /health-report` - 综合健康报告
- `GET /overview` - 看板总览

### 管理员后台 (`/api/v1/admin`)
- `GET /users` - 用户列表
- `PUT /users/{userId}/status` - 账号禁用/启用
- `POST /users/{userId}/reset-password` - 重置密码
- `PUT /config/ai-prompt` - 更新 AI Prompt
- `GET /logs` - 系统日志
- `GET /metrics` - 系统性能指标
- `GET /user-statistics` - 用户活跃度统计

---

## 📦 核心依赖

```xml
<!-- Spring Boot Web -->
<dependency>spring-boot-starter-web</dependency>

<!-- Spring Security -->
<dependency>spring-boot-starter-security</dependency>

<!-- Spring Data Redis -->
<dependency>spring-boot-starter-data-redis</dependency>

<!-- MyBatis-Plus (ORM 框架) -->
<dependency>com.baomidou:mybatis-plus-boot-starter:3.5.5</dependency>

<!-- MySQL 驱动 -->
<dependency>com.mysql:mysql-connector-j</dependency>

<!-- Lombok (简化代码) -->
<dependency>org.projectlombok:lombok</dependency>

<!-- Jackson (JSON 处理) -->
<dependency>com.fasterxml.jackson.core:jackson-databind</dependency>
```

---

## ⚙️ 配置说明

### application.yml
- **端口：** 8080
- **上下文路径：** `/api`
- **数据库：** MySQL 8.0+ (health_assistant)
- **Redis：** localhost:6379
- **CORS：** 允许 Vue 前端 (http://localhost:5173)

### 字符集
- **数据库：** utf8mb4_unicode_ci（支持emoji和多语言）

---

## 🚀 快速开始

### 1. 创建数据库
```sql
-- 执行 SQL 脚本：数据库设计_对应架构图.sql
```

### 2. 修改数据库配置
编辑 `application.yml`：
```yaml
spring:
  datasource:
    username: root          # 改为你的 MySQL 账号
    password: 123456        # 改为你的 MySQL 密码
```

### 3. 运行项目
```bash
mvn clean install
mvn spring-boot:run
```

### 4. 访问 API
```
http://localhost:8080/api/v1/...
```

---

## 📝 TODO 任务清单

### Service 层实现（关键业务逻辑）
- [ ] 用户注册/登录（BCrypt密码加密、JWT 生成）
- [ ] BMI 计算和健康评分
- [ ] AI LLM API 集成（OpenAI/百度/讯飞等）
- [ ] RAG（检索增强生成）上下文关联
- [ ] 打卡热力图生成
- [ ] 异常登录检测
- [ ] Redis 缓存策略

### Controller 层实现（参数验证、异常处理）
- [ ] 请求参数验证 (@Valid)
- [ ] 权限控制 (Spring Security)
- [ ] 日志拦截
- [ ] API 文档 (Swagger/SpringDoc)

### 前后端对接
- [ ] CORS 跨域测试
- [ ] JWT Token 认证
- [ ] 单元测试覆盖
- [ ] 性能压测

---

## 🔐 安全建议

1. **生产环境**
   - 关闭 SQL 日志
   - 使用配置中心管理密钥
   - 启用 HTTPS
   - 使用强密码策略

2. **认证授权**
   - 实现 JWT Token 刷新机制
   - 配置细粒度权限控制
   - 记录所有敏感操作日志

3. **数据保护**
   - 定期备份数据库
   - 加密敏感数据（密码使用 BCrypt）
   - 实现请求签名验证

---

## 📚 参考资源

- [Spring Boot 官方文档](https://spring.io/projects/spring-boot)
- [MyBatis-Plus 官方文档](https://baomidou.com/)
- [Redis 官方文档](https://redis.io/)
- [Vue 3 官方文档](https://vuejs.org/)

---

## 📞 联系方式

**开发者：** 梁毅恒  
**学号：** 2022184  
**指导教师：** 张俊凯

---

**最后更新：** 2026-03-05  
**项目版本：** v0.0.1-SNAPSHOT

