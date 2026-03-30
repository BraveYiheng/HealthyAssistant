package com.yiheng.healthyassistant.security;

import com.yiheng.healthyassistant.entity.SysUser;
import com.yiheng.healthyassistant.util.JsonUtil;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Base64;

/**
 * JWT 工具类（HS256）
 * 不依赖第三方库，便于毕业设计讲解实现原理
 */
@Slf4j
@Component
public class JwtTokenUtil {

    @Value("${jwt.secret:healthy-assistant-secret}")
    private String secret;

    @Value("${jwt.expiration-ms:86400000}") // 默认 1 天
    private long expirationMs;

    private static final Base64.Encoder BASE64_URL_ENCODER = Base64.getUrlEncoder().withoutPadding();
    private static final Base64.Decoder BASE64_URL_DECODER = Base64.getUrlDecoder();

    /**
     * 生成用户访问令牌
     */
    public String generateToken(SysUser user) {
        long now = System.currentTimeMillis();
        long exp = now + expirationMs;

        JwtPayload payload = new JwtPayload();
        payload.setSub(user.getUsername());
        payload.setUid(user.getId());
        payload.setRole(user.getRole());
        payload.setExp(exp);
        payload.setEmail(user.getEmail());
        String headerJson = "{\"alg\":\"HS256\",\"typ\":\"JWT\"}";
        String payloadJson = JsonUtil.toJson(payload);

        String headerPart = BASE64_URL_ENCODER.encodeToString(headerJson.getBytes(StandardCharsets.UTF_8));
        String payloadPart = BASE64_URL_ENCODER.encodeToString(payloadJson.getBytes(StandardCharsets.UTF_8));
        String unsigned = headerPart + "." + payloadPart;
        String signature = sign(unsigned);
        return unsigned + "." + signature;
    }

    /**
     * 从 token 中获取用户名
     */
    public String getUsername(String token) {
        JwtPayload payload = parsePayload(token);
        return payload != null ? payload.getSub() : null;
    }

    /**
     * 从 token 中获取用户ID
     */
    public Long getUserId(String token) {
        JwtPayload payload = parsePayload(token);
        return payload != null ? payload.getUid() : null;
    }

    /**
     * 从 token 中获取角色
     */
    public Integer getRole(String token) {
        JwtPayload payload = parsePayload(token);
        return payload != null ? payload.getRole() : null;
    }
    //从token中获取邮箱
    public String getEmail(String token) {
        JwtPayload payload = parsePayload(token);
        return payload != null ? payload.getEmail() : null;
    }
    /**
     * 校验 token 是否有效且未过期
     *
     * @param token token字符串
     * @param username 期望的用户名（可选）
     * @return true表示token有效，false表示无效
     */
    public boolean validateToken(String token, String username) {
        try {
            // 验证JWT格式：应包含三个用点号分隔的部分（header.payload.signature）
            String[] parts = token.split("\\.");
            if (parts.length != 3) {
                return false;
            }
            // 验证签名是否正确
            String unsigned = parts[0] + "." + parts[1];
            String expectedSig = sign(unsigned);
            if (!expectedSig.equals(parts[2])) {
                return false;
            }
            // 解析并验证负载数据
            JwtPayload payload = parsePayload(token);
            if (payload == null) {
                return false;
            }
            // 验证用户名是否匹配（若提供）
            if (username != null && !username.equals(payload.getSub())) {
                return false;
            }
            // 验证token是否已过期
            return payload.getExp() > Instant.now().toEpochMilli();
        } catch (Exception e) {
            log.warn("JWT token 验证失败", e);
            return false;
        }
    }

    /**
     * 使用 HmacSHA256 算法签名数据
     *
     * @param data 待签名的数据
     * @return Base64 URL编码后的签名
     */
    private String sign(String data) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            byte[] signatureBytes = mac.doFinal(data.getBytes(StandardCharsets.UTF_8));
            return BASE64_URL_ENCODER.encodeToString(signatureBytes);
        } catch (Exception e) {
            throw new IllegalStateException("JWT签名失败", e);
        }
    }

    /**
     * 解析 JWT 的 Payload 部分
     *
     * 解析步骤：
     * 1. 将 Token 按点号分割成 Header.Payload.Signature 三部分
     * 2. 检查是否正好有 3 部分（格式正确）
     * 3. 对 Payload 部分进行 Base64 URL 解码，得到 JSON 字符串
     * 4. 将 JSON 字符串反序列化为 JwtPayload 对象
     *
     * @param token JWT Token 字符串
     * @return 解析后的 Payload 对象，如果解析失败则返回 null
     */
    private JwtPayload parsePayload(String token) {
        try {
            // 1. 将 Token 字符串按点号分割
            String[] parts = token.split("\\.");

            // 2. 检查分割结果是否为 3 部分
            if (parts.length != 3) {
                return null;
            }

            // 3. 对第二部分（Payload）进行 Base64 URL 解码
            String payloadJson = new String(BASE64_URL_DECODER.decode(parts[1]), StandardCharsets.UTF_8);

            // 4. 将 JSON 字符串反序列化为 JwtPayload 对象
            return JsonUtil.fromJson(payloadJson, JwtPayload.class);
        } catch (Exception e) {
            // 如果解析过程中发生异常，记录警告日志并返回 null
            log.warn("JWT 负载解析失败", e);
            return null;
        }
    }

    /**
     * JWT 负载数据结构
     *
     * 说明：JWT 标准声明和自定义声明的组合
     * - 标准声明：sub（主体/用户名）、exp（过期时间）等
     * - 自定义声明：uid（用户ID）、role（角色）等
     *
     * 注意：这个类用于 Token 中的数据传输
     * - 不包含密码（安全考虑）
     * - 不包含 status 和权限（需要从数据库验证最新状态）
     * - 其他详细信息（如权限列表）在 LoginUserDetails 中处理
     */
    @Data
    public static class JwtPayload {
        /** 主体（Subject）：用户名，JWT 标准声明 */
        private String sub;

        /** 用户 ID：自定义声明 */
        private Long uid;

        /** 用户角色：自定义声明（1-管理员，其他-普通用户） */
        private Integer role;

        /** 过期时间（Expiration Time）：时间戳（毫秒），JWT 标准声明 */
        private Long exp;

        /** 邮箱：自定义声明 */
        private String email;
    }
}

