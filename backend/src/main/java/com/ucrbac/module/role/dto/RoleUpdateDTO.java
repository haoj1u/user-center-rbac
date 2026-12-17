package com.ucrbac.module.role.dto;

import com.ucrbac.common.enums.EnableStatus;
import com.ucrbac.module.role.enums.DataScope;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * 编辑角色。编码创建后不可修改，故不在本 DTO 中。
 */
public record RoleUpdateDTO(
        @NotBlank(message = "请输入角色名称")
        @Size(max = 50, message = "角色名称不能超过 50 个字符")
        String name,

        @NotNull(message = "请选择数据范围")
        DataScope dataScope,

        Integer sort,

        @Size(max = 200, message = "备注不能超过 200 个字符")
        String remark,

        @NotNull(message = "请选择状态")
        EnableStatus status
) {
}
