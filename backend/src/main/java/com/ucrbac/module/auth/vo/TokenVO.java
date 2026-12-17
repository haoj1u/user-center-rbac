package com.ucrbac.module.auth.vo;

/**
 * 登录 / 刷新令牌的返回体。
 *
 * @param accessToken  访问令牌（JWT，放在 Authorization: Bearer 中）
 * @param refreshToken 刷新令牌（随机串，仅用于 /auth/refresh）
 * @param expiresIn    访问令牌有效期（秒）
 */
public record TokenVO(String accessToken, String refreshToken, long expiresIn) {
}
