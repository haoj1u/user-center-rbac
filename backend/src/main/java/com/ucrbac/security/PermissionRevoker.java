package com.ucrbac.security;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.ucrbac.module.user.entity.SysUser;
import com.ucrbac.module.user.mapper.SysUserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.Optional;

/**
 * 权限失效执行器：自增权限版本号并清掉用户当前会话，使旧访问令牌与刷新令牌立即失效。
 * 用户状态 / 角色 / 权限发生影响鉴权的变更后必须调用。
 */
@Component
@RequiredArgsConstructor
public class PermissionRevoker {

    private final SysUserMapper userMapper;
    private final TokenStore tokenStore;

    public void revoke(Long userId) {
        if (userId == null) {
            return;
        }
        userMapper.update(null, Wrappers.<SysUser>lambdaUpdate()
                .eq(SysUser::getId, userId)
                .setSql("perm_version = perm_version + 1")
                .set(SysUser::getUpdatedAt, LocalDateTime.now()));
        tokenStore.clearUserSessions(userId);
    }

    public void revokeAll(Collection<Long> userIds) {
        Optional.ofNullable(userIds).ifPresent(ids -> ids.forEach(this::revoke));
    }
}
