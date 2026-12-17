package com.ucrbac.module.role.dto;

import jakarta.validation.constraints.NotNull;

import java.util.List;

/**
 * 为角色分配权限（全量覆盖；传空数组即清空权限）。
 */
public record AssignPermissionsDTO(
        @NotNull(message = "权限列表不能为空")
        List<Long> permissionIds
) {
}
