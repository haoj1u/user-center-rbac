package com.ucrbac.security;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ucrbac.config.JwtProperties;
import com.ucrbac.config.SecurityProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

/**
 * 令牌与权限缓存服务，负责 Redis 中的四组 key：
 * <ul>
 *   <li>{@code auth:session:{sid}} → 会话（用户、当前刷新令牌、权限版本）</li>
 *   <li>{@code auth:refresh:{token}} → 刷新令牌对应的用户与会话</li>
 *   <li>{@code auth:blacklist:{jti}} → 已登出的访问令牌</li>
 *   <li>{@code auth:perm:{userId}:{permVersion}} → 权限码缓存</li>
 *   <li>{@code auth:user-sid:{userId}} → 单账号模式下的当前会话 ID</li>
 * </ul>
 */
@Component
@RequiredArgsConstructor
public class TokenStore {

    private static final String SESSION_KEY = "auth:session:";
    private static final String REFRESH_KEY = "auth:refresh:";
    private static final String BLACKLIST_KEY = "auth:blacklist:";
    private static final String USER_SID_KEY = "auth:user-sid:";
    private static final String PERM_KEY = "auth:perm:";
    private static final Duration PERM_CACHE_TTL = Duration.ofMinutes(10);

    private final StringRedisTemplate redis;
    private final ObjectMapper objectMapper;
    private final JwtProperties jwtProperties;
    private final SecurityProperties securityProperties;

    public record SessionInfo(Long userId, String refreshToken, Integer permVersion) {
    }

    public record RefreshInfo(Long userId, String sid, String username, Integer permVersion) {
    }

    /** 新签发会话的引用：sid 写入访问令牌，refreshToken 交给客户端 */
    public record SessionRef(String sid, String refreshToken) {
    }

    /**
     * 创建新会话并签发刷新令牌。单账号模式下会清掉该用户之前的会话。
     */
    public SessionRef createSession(Long userId, String username, Integer permVersion) {
        boolean singleSession = securityProperties.singleSession();
        if (singleSession) {
            String oldSid = redis.opsForValue().get(USER_SID_KEY + userId);
            if (oldSid != null && !oldSid.isBlank()) {
                clearSession(oldSid);
            }
        }
        String sid = randomToken();
        String refreshToken = randomToken() + randomToken();
        Duration ttl = jwtProperties.refreshTtl();

        setJson(SESSION_KEY + sid, new SessionInfo(userId, refreshToken, permVersion), ttl);
        setJson(REFRESH_KEY + refreshToken, new RefreshInfo(userId, sid, username, permVersion), ttl);
        if (singleSession) {
            redis.opsForValue().set(USER_SID_KEY + userId, sid, ttl);
        }
        return new SessionRef(sid, refreshToken);
    }

    public SessionInfo findSession(String sid) {
        return getJson(SESSION_KEY + sid, SessionInfo.class);
    }

    public RefreshInfo findRefresh(String refreshToken) {
        return getJson(REFRESH_KEY + refreshToken, RefreshInfo.class);
    }

    /** 移除单个刷新令牌（刷新时轮换，旧刷新令牌立即作废） */
    public void deleteRefresh(String refreshToken) {
        redis.delete(REFRESH_KEY + refreshToken);
    }

    /** 清理会话及其关联的刷新令牌、单账号映射 */
    public void clearSession(String sid) {
        SessionInfo session = findSession(sid);
        if (session == null) {
            return;
        }
        redis.delete(SESSION_KEY + sid);
        redis.delete(REFRESH_KEY + session.refreshToken());
        String userSidKey = USER_SID_KEY + session.userId();
        String currentSid = redis.opsForValue().get(userSidKey);
        if (sid.equals(currentSid)) {
            redis.delete(userSidKey);
        }
    }

    /**
     * 清理指定用户的会话（禁用、改密、改角色、删角色等场景）。
     * 单账号模式下通过 auth:user-sid:{userId} 定位当前会话；非单账号模式没有该映射，只依赖权限版本号在刷新时生效。
     */
    public void clearUserSessions(Long userId) {
        String userSidKey = USER_SID_KEY + userId;
        String sid = redis.opsForValue().get(userSidKey);
        if (sid != null && !sid.isBlank()) {
            clearSession(sid);
            redis.delete(userSidKey);
        }
    }

    /** 登出：清会话 + 拉黑当前访问令牌 */
    public void revoke(String sid, String jti, Duration accessRemaining) {
        clearSession(sid);
        if (jti != null && !accessRemaining.isNegative() && !accessRemaining.isZero()) {
            redis.opsForValue().set(BLACKLIST_KEY + jti, "1", accessRemaining);
        }
    }

    public boolean isBlacklisted(String jti) {
        return jti != null && Boolean.TRUE.equals(redis.hasKey(BLACKLIST_KEY + jti));
    }

    public List<String> getCachedPermissions(Long userId, Integer permVersion) {
        String[] cached = getJson(PERM_KEY + userId + ":" + permVersion, String[].class);
        return cached == null ? null : Arrays.asList(cached);
    }

    public void cachePermissions(Long userId, Integer permVersion, List<String> codes) {
        setJson(PERM_KEY + userId + ":" + permVersion, codes.toArray(String[]::new), PERM_CACHE_TTL);
    }

    private static String randomToken() {
        return UUID.randomUUID().toString().replace("-", "");
    }

    private void setJson(String key, Object value, Duration ttl) {
        try {
            redis.opsForValue().set(key, objectMapper.writeValueAsString(value), ttl);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Redis 序列化失败", e);
        }
    }

    private <T> T getJson(String key, Class<T> type) {
        String json = redis.opsForValue().get(key);
        if (json == null) {
            return null;
        }
        try {
            return objectMapper.readValue(json, type);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Redis 反序列化失败", e);
        }
    }
}
