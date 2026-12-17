package com.ucrbac.common;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.util.StringUtils;

/**
 * 请求信息提取工具。
 */
public final class WebUtils {

    private WebUtils() {
    }

    /** 取真实客户端 IP；经反向代理时优先取 X-Forwarded-For 第一个地址 */
    public static String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (isValid(ip)) {
            return truncate(ip.split(",")[0].trim(), 64);
        }
        ip = request.getHeader("X-Real-IP");
        if (isValid(ip)) {
            return truncate(ip.trim(), 64);
        }
        return truncate(request.getRemoteAddr(), 64);
    }

    public static String getUserAgent(HttpServletRequest request) {
        return truncate(request.getHeader("User-Agent"), 500);
    }

    private static boolean isValid(String ip) {
        return StringUtils.hasText(ip) && !"unknown".equalsIgnoreCase(ip);
    }

    private static String truncate(String value, int maxLength) {
        if (value == null) {
            return "";
        }
        return value.length() > maxLength ? value.substring(0, maxLength) : value;
    }
}
