package com.ucrbac.module.user.dto;

import jakarta.validation.constraints.NotNull;

import java.util.List;

/**
 * 为用户分配角色（全量覆盖；传空数组即清空角色）。
 */
public record AssignRolesDTO(
        @NotNull(message = "角色列表不能为空")
        List<Long> roleIds
) {
}
