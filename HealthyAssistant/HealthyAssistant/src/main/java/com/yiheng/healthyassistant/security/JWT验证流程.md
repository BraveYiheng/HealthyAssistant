# JWT 验证流程详解

## 简要概述
前端：登录拿到 token 后存入 sessionStorage，每次请求自动加 Authorization: Bearer <token>；遇到 401 会清 token 并跳转登录页。
后端：登录成功生成 JWT；Spring Security 配置为 无状态，通过 JwtAuthenticationFilter 从请求头解析 Bearer Token、校验签名与过期时间，并写入 SecurityContext 完成认证。
## 概述

本系统采用 **JWT（JSON Web Token）无状态认证** 方式，实现前后端分离的身份认证。整个流程分为三个阶段：**登录阶段**、**验证阶段**、**授权阶段**。

---

## 1. JWT 的三个组成部分

JWT 格式：`Header.Payload.Signature`

### Header（头部）
```json
{
  "alg": "HS256",
  "typ": "JWT"
}
```
- `alg`：签名算法（本系统使用 HS256）
- `typ`：Token 类型（JWT）

### Payload（负载）
```json
{
  "sub": "username",
  "uid": 123,
  "role": 1,
  "email": "user@example.com",
  "exp": 1704067200000
}
```
- `sub`：主体，通常是用户名
- `uid`：用户 ID
- `role`：用户角色（1-管理员，其他-普通用户）
- `email`：邮箱
- `exp`：过期时间戳（毫秒）

### Signature（签名）
```
HMACSHA256(
  base64(header) + "." + base64(payload),
  secret_key
)
```
- 使用服务器秘钥对 Header.Payload 进行 HmacSHA256 签名
- 确保 Token 未被篡改

---

## 2. 登录阶段（Token 生成）

### 流程图
```
前端登录表单
    ↓
SysUserController.login()
    ↓
SysUserService.loginUser()
    ↓ (验证用户名、密码、账号状态)
JwtTokenUtil.generateToken()
    ↓
返回 Token 给前端
    ↓
前端存储 Token 到 localStorage
```

### 详细步骤

#### 2.1 用户提交登录信息
```java
// 前端请求
POST /api/v1/users/login
Content-Type: application/json

{
  "username": "zhangsan",
  "password": "123456"
}
```

#### 2.2 控制层处理
```java
// SysUserController.java
@PostMapping("/login")
public ApiResponse<LoginResponse> login(@RequestBody LoginRequest loginReq) {
    // 1. 从请求体中获取用户名和密码
    String username = loginReq.getUsername();
    String password = loginReq.getPassword();
    
    // 2. 调用服务层进行登录验证
    SysUser user = sysUserService.loginUser(username, password);
    
    // 3. 验证通过，生成 JWT Token
    String token = jwtTokenUtil.generateToken(user);
    
    // 4. 返回响应
    return ApiResponse.success(resp);
}
```

#### 2.3 服务层验证
```java
// SysUserService.loginUser()
SysUser loginUser(String username, String password) {
    // 1. 查询数据库是否存在该用户
    SysUser user = database.select(username);
    
    if (user == null) {
        throw new BusinessException(400, "用户不存在");
    }
    
    // 2. 检查用户状态（禁用/启用）
    if (user.getStatus() == 0) {
        throw new BusinessException(403, "账号已被禁用");
    }
    
    // 3. 验证密码是否正确（使用 BCrypt 比对）
    if (!passwordEncoder.matches(password, user.getPassword())) {
        // 记录登录失败次数
        user.setLoginFailCount(user.getLoginFailCount() + 1);
        throw new BusinessException(401, "用户名或密码错误");
    }
    
    // 4. 登录成功，更新用户信息
    user.setLoginFailCount(0);  // 重置失败计数
    user.setLastLoginAt(now);    // 记录登录时间
    
    return user;
}
```

#### 2.4 生成 Token
```java
// JwtTokenUtil.generateToken()
public String generateToken(SysUser user) {
    // 1. 创建 Payload
    JwtPayload payload = new JwtPayload();
    payload.setSub(user.getUsername());
    payload.setUid(user.getId());
    payload.setRole(user.getRole());
    payload.setExp(System.currentTimeMillis() + expirationMs);
    
    // 2. 编码 Header 和 Payload
    String headerPart = base64Encode(headerJson);
    String payloadPart = base64Encode(payloadJson);
    String unsigned = headerPart + "." + payloadPart;
    
    // 3. 计算签名
    String signature = HmacSHA256(unsigned, secretKey);
    
    // 4. 返回完整 Token
    return unsigned + "." + signature;
}
```

#### 2.5 前端存储 Token
```javascript
// LoginView.vue
async function handleLogin() {
    const response = await fetch('/api/v1/users/login', {
        method: 'POST',
        body: JSON.stringify({ username, password })
    });
    
    const data = response.json();
    
    // 存储 Token 到 localStorage
    localStorage.setItem('token', data.data.token);
    
    // 重定向到首页
    router.push('/');
}
```

---

## 3. 验证阶段（Token 验证和认证）

### 流程图
```
前端发送请求（带 Token）
    ↓
JwtAuthenticationFilter.doFilterInternal()
    ↓
提取 Authorization header
    ↓
JwtTokenUtil.getUsername() 从 Token 中提取用户名
    ↓
CustomUserDetailsService.loadUserByUsername()
    ↓
JwtTokenUtil.validateToken() 验证 Token
    ↓ (验证格式、签名、过期时间)
SecurityContext.setAuthentication()
    ↓
后续请求中可通过 SecurityContextHolder 获取用户信息
```

### 详细步骤

#### 3.1 前端发送请求
```javascript
// 任何需要认证的请求
const headers = {
    'Authorization': `Bearer ${localStorage.getItem('token')}`
};

fetch('/api/v1/users/profile', {
    method: 'GET',
    headers: headers
});
```

#### 3.2 过滤器拦截请求
```java
// JwtAuthenticationFilter.doFilterInternal()
protected void doFilterInternal(HttpServletRequest request, 
                                HttpServletResponse response, 
                                FilterChain filterChain) {
    // 1. 获取 Authorization header
    String authHeader = request.getHeader("Authorization");
    String token = null;
    String username = null;
    
    // 2. 提取 Token（去掉 "Bearer " 前缀）
    if (authHeader != null && authHeader.startsWith("Bearer ")) {
        token = authHeader.substring(7);
        // "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiJ6aGFuZ3NhbiIsInVpZCI6MTIzfQ...."
        
        // 3. 从 Token 中提取用户名
        username = jwtTokenUtil.getUsername(token);
        // 得到 "zhangsan"
    }
    
    // 4. 如果成功提取用户名，进行认证
    if (username != null && 
        SecurityContextHolder.getContext().getAuthentication() == null) {
        
        // 5. 从数据库加载用户完整信息
        UserDetails userDetails = 
            userDetailsService.loadUserByUsername(username);
        
        // 6. 验证 Token 有效性
        if (jwtTokenUtil.validateToken(token, username)) {
            // 7. 创建认证对象
            UsernamePasswordAuthenticationToken authentication =
                new UsernamePasswordAuthenticationToken(
                    userDetails,
                    null,
                    userDetails.getAuthorities());
            
            // 8. 存入 SecurityContext
            SecurityContextHolder.getContext()
                .setAuthentication(authentication);
        }
    }
    
    // 9. 继续执行过滤器链
    filterChain.doFilter(request, response);
}
```

#### 3.3 验证 Token
```java
// JwtTokenUtil.validateToken()
public boolean validateToken(String token, String username) {
    try {
        // 1. 检查 Token 格式（应有 3 部分：Header.Payload.Signature）
        String[] parts = token.split("\\.");
        if (parts.length != 3) {
            return false;  // 格式错误
        }
        
        // 2. 验证签名
        String unsigned = parts[0] + "." + parts[1];
        String expectedSig = HmacSHA256(unsigned, secretKey);
        if (!expectedSig.equals(parts[2])) {
            return false;  // 签名不匹配（Token 被篡改）
        }
        
        // 3. 解析 Payload
        JwtPayload payload = parsePayload(token);
        if (payload == null) {
            return false;  // Payload 解析失败
        }
        
        // 4. 验证用户名
        if (username != null && !username.equals(payload.getSub())) {
            return false;  // 用户名不匹配
        }
        
        // 5. 验证过期时间
        long currentTime = System.currentTimeMillis();
        if (payload.getExp() <= currentTime) {
            return false;  // Token 已过期
        }
        
        return true;  // Token 有效
    } catch (Exception e) {
        return false;
    }
}
```

#### 3.4 加载用户详情
```java
// CustomUserDetailsService.loadUserByUsername()
@Override
public UserDetails loadUserByUsername(String username) 
    throws UsernameNotFoundException {
    
    // 1. 从数据库查询用户
    SysUser user = sysUserMapper.select(username);
    
    if (user == null) {
        throw new UsernameNotFoundException(
            "用户不存在: " + username);
    }
    
    // 2. 转换为 LoginUserDetails（包含权限信息）
    return new LoginUserDetails(user);
}
```

#### 3.5 设置认证上下文
```java
// LoginUserDetails 中的权限转换
String roleCode = (role == 1) ? "ROLE_ADMIN" : "ROLE_USER";
this.authorities = List.of(
    new SimpleGrantedAuthority(roleCode)
);
```

---

## 4. 授权阶段（权限检查）

### 流程图
```
请求到达受保护的接口
    ↓
Spring Security 权限检查
    ↓
从 SecurityContext 中获取用户权限
    ↓ (检查是否拥有所需权限)
允许访问 / 拒绝访问
```

### 详细步骤

#### 4.1 权限检查配置
```java
// SecurityConfig.java
.authorizeHttpRequests(auth -> auth
    // 不需认证
    .requestMatchers("/v1/users/register").permitAll()
    .requestMatchers("/v1/users/login").permitAll()
    
    // 需要 ADMIN 角色
    .requestMatchers("/v1/admin/**").hasRole("ADMIN")
    
    // 其他请求需要认证
    .anyRequest().authenticated()
)
```

#### 4.2 业务层获取当前用户
```java
// SysUserController.java
@GetMapping("/profile")
public ApiResponse<SysUser> getUserProfile() {
    // 1. 从 SecurityContext 中获取当前用户 ID
    Long userId = SecurityUtil.getCurrentUserId();
    
    if (userId == null) {
        return ApiResponse.fail(401, "用户未登录");
    }
    
    // 2. 根据用户 ID 查询用户信息
    SysUser user = sysUserService.getById(userId);
    
    // 3. 返回用户信息
    return ApiResponse.success(user);
}
```

#### 4.3 SecurityUtil 工具类
```java
// SecurityUtil.java
public static Long getCurrentUserId() {
    // 获取当前线程的认证信息
    Authentication authentication = 
        SecurityContextHolder.getContext().getAuthentication();
    
    if (authentication == null || 
        !(authentication.getPrincipal() instanceof LoginUserDetails details)) {
        return null;  // 用户未登录
    }
    
    return details.getId();
}
```

---

## 5. 完整请求流程示例

### 登录流程
```
1. 前端
   POST /api/v1/users/login
   { username: "zhangsan", password: "123456" }

2. 后端 SysUserController.login()
   ↓
3. 后端 SysUserService.loginUser()
   - 查询用户：SELECT * FROM sys_user WHERE username = 'zhangsan'
   - 验证密码：BCryptPasswordEncoder.matches()
   - 更新信息：UPDATE sys_user SET login_fail_count=0, last_login_at=now()
   ↓
4. 后端 JwtTokenUtil.generateToken()
   - 创建 Payload：{ sub: 'zhangsan', uid: 123, role: 1, exp: xxx }
   - 编码：Base64URL(header).Base64URL(payload)
   - 签名：HmacSHA256(header.payload, secretKey)
   - 返回：header.payload.signature
   ↓
5. 前端
   响应：{ code: 200, data: { token: "xxx", userId: 123, ... } }
   存储：localStorage.setItem('token', 'xxx')
```

### 后续请求流程
```
1. 前端
   GET /api/v1/users/profile
   Headers: { Authorization: "Bearer xxx" }

2. Spring Security 过滤器链
   ↓
3. JwtAuthenticationFilter.doFilterInternal()
   - 提取 Token：authHeader.substring(7)
   - 获取用户名：JwtTokenUtil.getUsername(token) → "zhangsan"
   ↓
4. CustomUserDetailsService.loadUserByUsername("zhangsan")
   - 查询用户：SELECT * FROM sys_user WHERE username = 'zhangsan'
   - 转换：new LoginUserDetails(user)
   - 返回：包含权限的 UserDetails
   ↓
5. JwtTokenUtil.validateToken(token, "zhangsan")
   - 验证格式：3 部分
   - 验证签名：HmacSHA256(header.payload, secretKey) == signature
   - 验证过期：exp > now()
   ↓
6. SecurityContextHolder.getContext().setAuthentication(...)
   - 存储认证信息到当前线程
   ↓
7. 业务方法执行
   - SecurityUtil.getCurrentUserId() → 123
   - 处理业务逻辑
   ↓
8. 返回响应
   { code: 200, data: {...} }
```

---

## 6. 密码加密和验证

### BCrypt 密码加密
```java
// 注册时：密码加密并存入数据库
PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
String plainPassword = "123456";
String encodedPassword = passwordEncoder.encode(plainPassword);
// 存入数据库的是 encodedPassword，不是明文密码

// 登录时：验证密码
String inputPassword = "123456";
boolean isMatches = passwordEncoder.matches(
    inputPassword,
    user.getPassword()  // 数据库中的加密密码
);
```

### BCrypt 的特性
1. **单向加密**：加密后的密码无法解密
2. **自适应**：加密过程中加入随机 salt，防止彩虹表攻击
3. **时间消耗**：加密过程中人为增加 CPU 消耗，使破解变得困难

---

## 7. Token 过期和刷新

### Token 过期处理
```java
// application.yml 配置
jwt:
  secret: healthy-assistant-secret-key
  expiration-ms: 86400000  # 1 天（毫秒）
```

### Token 过期响应
```
当前端发送过期的 Token 时：
1. JwtTokenUtil.validateToken() 返回 false
2. JwtAuthenticationFilter 不会设置认证信息
3. 请求被拒绝，返回 401 Unauthorized
4. 前端收到 401，应清除 Token 并重定向到登录页
```

### 刷新 Token（可选实现）
```
如果需要刷新 Token，可以：
1. 在生成 Token 时，同时生成一个 RefreshToken（有效期更长）
2. Token 过期时，前端使用 RefreshToken 调用 /api/v1/users/refresh 接口
3. 后端验证 RefreshToken 有效，生成新的 Token 返回给前端
4. 前端更新本地存储的 Token
```

---

## 8. 安全考虑

### 传输安全
- **必须使用 HTTPS**：防止 Token 在传输过程中被截获
- **不要在 URL 中传递 Token**：应该放在 Authorization header 中

### 存储安全
- **前端不要存储在全局变量中**：容易被 XSS 攻击
- **存储在 localStorage**：刷新页面后不会丢失
- **存储在 Cookie（HttpOnly）**：防止 XSS 访问，但需要配置 CSRF 保护

### Token 安全
- **秘钥保管好**：不要硬编码在代码中，应该在环境变量或配置中
- **Token 有效期要合理**：太长容易被破解，太短影响体验
- **支持 Token 黑名单**：用户登出时，将 Token 加入黑名单（可选）

---

## 9. 文件说明

| 文件 | 职责 |
|-----|------|
| `JwtTokenUtil.java` | JWT Token 的生成、解析、验证 |
| `JwtAuthenticationFilter.java` | 拦截请求，验证 Token，设置认证信息 |
| `CustomUserDetailsService.java` | 根据用户名从数据库加载用户信息 |
| `LoginUserDetails.java` | 封装用户信息和权限 |
| `SecurityConfig.java` | Spring Security 配置，定义授权规则 |
| `SecurityUtil.java` | 从 SecurityContext 中获取当前用户信息 |

---

## 10. 总结

JWT 验证流程是一个无状态的身份认证方式：
1. **用户登录** → 后端生成 Token 返回
2. **用户请求** → 前端在 Authorization header 中发送 Token
3. **后端验证** → 验证 Token 的有效性和用户身份
4. **权限检查** → 检查用户是否有权访问该资源
5. **业务执行** → 执行业务逻辑并返回结果

整个过程不需要服务器端维护会话状态，适合微服务、移动应用等分布式系统。

