package com.ucrbac.module.profile.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record ChangePasswordDTO(
        @NotBlank(message = "请输入原密码")
        @Size(max = 100, message = "原密码长度不能超过 100")
        String oldPassword,

        @NotBlank(message = "请输入新密码")
        @Pattern(regexp = "^(?=.*[A-Za-z])(?=.*\\d).{6,32}$", message = "新密码需为 6-32 位且同时包含字母和数字")
        String newPassword
) {
}
