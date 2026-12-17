package com.ucrbac.module.user.vo;

import com.ucrbac.module.user.enums.Gender;
import com.ucrbac.module.user.enums.UserStatus;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 用户列表 / 编辑回显数据。不包含密码与哈希。
 */
@Data
public class UserVO {

    private Long id;
    private String username;
    private String nickname;
    private String phone;
    private String email;
    private Gender gender;
    private LocalDate birthday;
    private String signature;
    private UserStatus status;
    private List<Long> roleIds;
    private List<String> roles;
    private LocalDateTime lastLoginAt;
    private String lastLoginIp;
    private LocalDateTime createdAt;
}
