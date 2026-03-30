package com.yiheng.healthyassistant.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * JWT 认证过滤器
 *
 * 职责：
 * 1. 拦截所有 HTTP 请求
 * 2. 从 Authorization header 中提取 JWT Token
 * 3. 验证 Token 的合法性和有效性
 * 4. 将用户信息存入 SecurityContext，供后续使用
 *
 * 流程：
 * 请求 → 提取 Token → 解析用户名 → 加载用户信息 → 验证 Token → 存入 SecurityContext → 继续请求处理
 *
 * @author 梁毅恒
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtTokenUtil jwtTokenUtil;
    private final UserDetailsService userDetailsService;

    /**
     * 过滤器核心方法
     *
     * @param request HTTP 请求对象
     * @param response HTTP 响应对象
     * @param filterChain 过滤器链
     * @throws ServletException servlet 异常
     * @throws IOException IO 异常
     */
    @Override
    protected void doFilterInternal(@NonNull HttpServletRequest request,
                                    @NonNull HttpServletResponse response,
                                    @NonNull FilterChain filterChain) throws ServletException, IOException {

        // 1. 从 Authorization header 中提取 Bearer token
        String authHeader = request.getHeader("Authorization");
        String token = null;
        String username = null;

        // 2. 解析 Authorization: Bearer <token> 格式
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            token = authHeader.substring(7);
            // 从 Token 中提取用户名
            username = jwtTokenUtil.getUsername(token);
        }

        // 3. 如果提取到用户名且 SecurityContext 中还无认证信息，进行验证和认证
        if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
            // 4. 从数据库加载用户信息（带权限（管理员/普通用户）的实现了UserDetails的LoginUserDetails）
            UserDetails userDetails = userDetailsService.loadUserByUsername(username);

            // 5. 验证 Token 的有效性（签名、过期时间等）
            if (jwtTokenUtil.validateToken(token, userDetails.getUsername())) {
                // 6. Token 有效，创建认证对象
                UsernamePasswordAuthenticationToken authentication =
                        new UsernamePasswordAuthenticationToken(
                                userDetails,
                                null,
                                userDetails.getAuthorities());

                // 7. 添加请求详情
                authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

                // 8. 将认证信息存入 SecurityContext
                SecurityContextHolder.getContext().setAuthentication(authentication);
                System.out.println("用户 " + username + " 已通过 JWT 认证"+"，权限: " + userDetails.getAuthorities());
            }
        }

        // 9. 继续执行过滤器链
        filterChain.doFilter(request, response);
    }
}

