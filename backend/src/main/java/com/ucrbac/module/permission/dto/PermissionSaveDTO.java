package com.ucrbac.module.permission.dto;

import com.ucrbac.common.enums.EnableStatus;
import com.ucrbac.module.permission.enums.PermissionType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * 权限节点保存入参（新增 / 编辑共用）。类型相关的必填与互斥规则在 Service 中校验。
 */
public record PermissionSaveDTO(
        /** 父级 ID，缺省 0 表示根节点 */
        Long parentId,

        @NotNull(message = "请选择权限类型")
        PermissionType type,

        @NotBlank(message = "请输入权限名称")
        @Size(max = 50, message = "权限名称不能超过 50 个字符")
        String name,

        @Size(max = 100, message = "权限标识不能超过 100 个字符")
        String code,

        @Size(max = 200, message = "路由路径不能超过 200 个字符")
        String path,

        @Size(max = 200, message = "组件路径不能超过 200 个字符")
        String component,

        @Size(max = 50, message = "图标不能超过 50 个字符")
        String icon,

        @Size(max = 10, message = "请求方法不能超过 10 个字符")
        String method,

        Integer sort,

        /** 1 显示 0 隐藏，缺省 1 */
        Integer visible,

        /** 缺省为启用 */
        EnableStatus status
) {
}
