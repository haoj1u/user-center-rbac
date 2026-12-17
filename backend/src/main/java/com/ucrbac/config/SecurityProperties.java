package com.ucrbac.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 业务安全策略配置，对应 application.yml 的 app.security。
 *
 * @param singleSession 单账号互踢：同一用户仅保留最新一个会话，重新登录后旧令牌立即失效
 */
@ConfigurationProperties(prefix = "app.security")
public record SecurityProperties(boolean singleSession) {
}
