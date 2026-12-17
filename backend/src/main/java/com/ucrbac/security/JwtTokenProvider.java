package com.ucrbac.security;

import com.ucrbac.config.JwtProperties;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import java.util.UUID;

/**
 * 访问令牌的签发与解析（HS256）。
 * 刷新令牌是随机串，不走 JWT，由 TokenStore 管理。
 */
@Component
public class JwtTokenProvider {

    public static final String CLAIM_USERNAME = "username";
    public static final String CLAIM_PERM_VERSION = "pv";
    public static final String CLAIM_SESSION_ID = "sid";

    private final JwtProperties properties;
    private final SecretKey secretKey;

    public JwtTokenProvider(JwtProperties properties) {
        this.properties = properties;
        this.secretKey = Keys.hmacShaKeyFor(Decoders.BASE64.decode(properties.secret()));
    }

    public String createAccessToken(Long userId, String username, Integer permVersion, String sid) {
        Instant now = Instant.now();
        Instant expiresAt = now.plus(properties.accessTtl());
        return Jwts.builder()
                .id(UUID.randomUUID().toString())
                .subject(String.valueOf(userId))
                .issuer(properties.issuer())
                .claim(CLAIM_USERNAME, username)
                .claim(CLAIM_PERM_VERSION, permVersion)
                .claim(CLAIM_SESSION_ID, sid)
                .issuedAt(Date.from(now))
                .expiration(Date.from(expiresAt))
                .signWith(secretKey)
                .compact();
    }

    /**
     * 校验签名、签发者与过期时间，失败抛 {@link io.jsonwebtoken.JwtException}。
     */
    public AccessTokenClaims parseAccessToken(String token) {
        Claims claims = Jwts.parser()
                .verifyWith(secretKey)
                .requireIssuer(properties.issuer())
                .build()
                .parseSignedClaims(token)
                .getPayload();
        Long userId = Long.valueOf(claims.getSubject());
        String username = claims.get(CLAIM_USERNAME, String.class);
        Integer permVersion = claims.get(CLAIM_PERM_VERSION, Integer.class);
        String sid = claims.get(CLAIM_SESSION_ID, String.class);
        return new AccessTokenClaims(userId, username, permVersion, sid, claims.getId(),
                claims.getExpiration().toInstant());
    }

    public Duration accessTtl() {
        return properties.accessTtl();
    }

    public record AccessTokenClaims(Long userId, String username, Integer permVersion,
                                    String sid, String jti, Instant expiresAt) {
    }
}
