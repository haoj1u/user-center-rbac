package com.ucrbac.security;

import com.ucrbac.module.permission.service.PermissionService;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

/**
 * 解析 Bearer 访问令牌并写入 SecurityContext。
 * 任何一步校验失败都按「未认证」继续，由 RestAuthenticationEntryPoint 统一返回 401。
 */
@Slf4j
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final String BEARER_PREFIX = "Bearer ";

    private final JwtTokenProvider jwtTokenProvider;
    private final TokenStore tokenStore;
    private final PermissionService permissionService;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        String header = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (StringUtils.hasText(header) && header.startsWith(BEARER_PREFIX)) {
            authenticate(header.substring(BEARER_PREFIX.length()), request);
        }
        filterChain.doFilter(request, response);
    }

    private void authenticate(String token, HttpServletRequest request) {
        JwtTokenProvider.AccessTokenClaims claims;
        try {
            claims = jwtTokenProvider.parseAccessToken(token);
        } catch (JwtException | IllegalArgumentException e) {
            log.debug("访问令牌解析失败: {}", e.getMessage());
            return;
        }
        if (!isSessionActive(claims)) {
            return;
        }
        List<String> codes = permissionService.listCodes(claims.userId(), claims.permVersion());
        List<SimpleGrantedAuthority> authorities = codes.stream()
                .map(SimpleGrantedAuthority::new)
                .toList();
        LoginUser principal = new LoginUser(claims.userId(), claims.username(), claims.permVersion(),
                claims.sid(), claims.jti(), claims.expiresAt());
        UsernamePasswordAuthenticationToken authentication =
                new UsernamePasswordAuthenticationToken(principal, null, authorities);
        authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
        SecurityContextHolder.getContext().setAuthentication(authentication);
    }

    /**
     * 令牌是否仍然有效：未被登出拉黑 + 会话存在 + 会话归属一致 + 权限版本一致。
     */
    private boolean isSessionActive(JwtTokenProvider.AccessTokenClaims claims) {
        if (tokenStore.isBlacklisted(claims.jti())) {
            return false;
        }
        TokenStore.SessionInfo session = tokenStore.findSession(claims.sid());
        return session != null
                && session.userId().equals(claims.userId())
                && session.permVersion().equals(claims.permVersion());
    }
}
