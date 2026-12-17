package com.ucrbac.module.profile.service;

import com.ucrbac.module.profile.dto.ChangePasswordDTO;
import com.ucrbac.module.profile.dto.ProfileUpdateDTO;

public interface ProfileService {

    void update(Long userId, ProfileUpdateDTO dto);

    /**
     * 修改密码：校验原密码后更新，并强制该用户重新登录。
     */
    void changePassword(Long userId, ChangePasswordDTO dto);
}
