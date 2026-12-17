package com.ucrbac.module.role.dto;

import com.ucrbac.common.enums.EnableStatus;
import com.ucrbac.module.role.enums.DataScope;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record RoleCreateDTO(
        @NotBlank(message = "请输入角色编码")
        @Pattern(regexp = "^[A-Za-z][A-Za-z0-9_:-]{1,49}$",
                message = "角色编码需以字母开头，2-50 位字母、数字、下划线、中划线或冒号")
        String code,

        @NotBlank(message = "请输入角色名称")
        @Size(max = 50, message = "角色名称不能超过 50 个字符")
        String name,

        @NotNull(message = "请选择数据范围")
        DataScope dataScope,

        Integer sort,

        @Size(max = 200, message = "备注不能超过 200 个字符")
        String remark,

        /** 缺省为启用 */
        EnableStatus status
) {
}
