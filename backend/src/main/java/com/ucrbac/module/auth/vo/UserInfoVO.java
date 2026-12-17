package com.ucrbac.module.auth.vo;

import com.ucrbac.module.user.enums.Gender;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

/**
 * 当前登录用户信息。字段名与前端 UserInfo 类型保持一致，禁止包含密码。
 */
@Data
public class UserInfoVO {

    private Long id;
    private String username;
    private String nickname;
    private String avatar;
    private String phone;
    private String email;
    private Gender gender;
    private LocalDate birthday;
    private String signature;
    private List<String> roles;
    private List<String> permissions;
}
