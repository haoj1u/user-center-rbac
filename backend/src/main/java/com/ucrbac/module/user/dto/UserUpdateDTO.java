package com.ucrbac.module.user.dto;

import com.ucrbac.module.user.enums.Gender;
import com.ucrbac.module.user.enums.UserStatus;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

/**
 * 编辑用户资料。全量提交：nickname / phone / email / birthday / signature 传 null 即清空；status 传 null 表示不修改。
 */
public record UserUpdateDTO(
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

        UserStatus status
) {
}
