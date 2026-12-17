package com.ucrbac.module.user.dto;

/**
 * 用户分页查询条件。status 直接接收码值 1 启用 / 0 禁用。
 */
public record UserQuery(
        Integer page,
        Integer size,
        String username,
        String nickname,
        String phone,
        Integer status
) {
}
