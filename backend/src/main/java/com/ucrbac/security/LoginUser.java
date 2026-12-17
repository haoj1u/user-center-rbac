package com.ucrbac.security;

import java.time.Instant;

/**
 * 已认证用户主体，由 JwtAuthenticationFilter 解析令牌后写入 SecurityContext。
 *
 * @param userId      用户 ID
 * @param username    用户名
 * @param permVersion 令牌签发时的权限版本号
 * @param sid         会话 ID（对应 Redis auth:session:{sid}）
 * @param jti         令牌唯一 ID（登出时用于拉黑）
 * @param expiresAt   令牌过期时间
 */
public record LoginUser(Long userId, String username, Integer permVersion, String sid, String jti, Instant expiresAt) {
}
