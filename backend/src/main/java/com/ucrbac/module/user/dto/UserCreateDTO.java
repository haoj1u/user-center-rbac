package com.ucrbac.module.user.dto;

import com.ucrbac.module.user.enums.Gender;
import com.ucrbac.module.user.enums.UserStatus;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.List;

public record UserCreateDTO(
        @NotBlank(message = "请输入用户名")
        @Pattern(regexp = "^[a-zA-Z0-9_-]{3,50}$", message = "用户名需为 3-50 位字母、数字、下划线或中划线")
        String username,

        @NotBlank(message = "请输入初始密码")
        @Pattern(regexp = "^(?=.*[A-Za-z])(?=.*\\d).{6,32}$", message = "密码需为 6-32 位且同时包含字母和数字")
        String password,

        @Size(max = 50, message = "昵称不能超过 50 个字符")
        String nickname,

        @Pattern(regexp = "^$|^1[3-9]\\d{9}$", message = "手机号格式不正确")
        String phone,

        @Email(message = "邮箱格式不正确")
        @Size(max = 100, message = "邮箱不能超过 100 个字符")
        String email,

        Gender gender,

        @Past(message = "生日不能晚于今天")
        LocalDate birthday,

        @Size(max = 200, message = "签名不能超过 200 个字符")
        String signature,

        /** 缺省为启用 */
        UserStatus status,

        List<Long> roleIds
) {
}
