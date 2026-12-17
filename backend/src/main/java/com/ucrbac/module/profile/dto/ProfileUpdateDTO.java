package com.ucrbac.module.profile.dto;

import com.ucrbac.module.user.enums.Gender;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

/**
 * 修改个人资料（全量提交：可空字段传 null 即清空）。
 * 用户名、状态、角色不在此修改。
 */
public record ProfileUpdateDTO(
        @Size(max = 50, message = "昵称不能超过 50 个字符")
        String nickname,

        @Pattern(regexp = "^$|^1[3-9]\\d{9}$", message = "手机号格式不正确")
        String phone,

        @Email(message = "邮箱格式不正确")
        @Size(max = 100, message = "邮箱不能超过 100 个字符")
        String email,

        @Size(max = 255, message = "头像地址不能超过 255 个字符")
        String avatar,

        Gender gender,

        @Past(message = "生日不能晚于今天")
        LocalDate birthday,

        @Size(max = 200, message = "签名不能超过 200 个字符")
        String signature
) {
}
