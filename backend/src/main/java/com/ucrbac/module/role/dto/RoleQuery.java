package com.ucrbac.module.role.dto;

/**
 * 角色分页查询条件。status 直接接收码值 1 启用 / 0 禁用；keyword 同时匹配编码与名称。
 */
public record RoleQuery(
        Integer page,
        Integer size,
        String keyword,
        Integer status
) {
}
