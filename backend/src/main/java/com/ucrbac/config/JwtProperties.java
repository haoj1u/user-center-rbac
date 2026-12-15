package com.ucrbac.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

/**
 * JWT 与令牌策略配置，对应 application.yml 的 app.jwt。
 *
 * @param secret     HMAC 密钥（Base64），至少 32 字节
 * @param issuer     签发者
 * @param accessTtl  访问令牌有效期
 * @param refreshTtl 刷新令牌有效期
 */
@ConfigurationProperties(prefix = "app.jwt")
public record JwtProperties(String secret, String issuer, Duration accessTtl, Duration refreshTtl) {
}
