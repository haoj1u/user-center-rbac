package com.ucrbac.module.user.service;

import com.ucrbac.common.PageResult;
import com.ucrbac.module.user.dto.AssignRolesDTO;
import com.ucrbac.module.user.dto.ResetPasswordDTO;
import com.ucrbac.module.user.dto.UserCreateDTO;
import com.ucrbac.module.user.dto.UserQuery;
import com.ucrbac.module.user.dto.UserStatusDTO;
import com.ucrbac.module.user.dto.UserUpdateDTO;
import com.ucrbac.module.user.vo.UserVO;

public interface UserService {

    PageResult<UserVO> page(UserQuery query);

    Long create(UserCreateDTO dto);

    void update(Long id, UserUpdateDTO dto);

    void delete(Long id);

    void resetPassword(Long id, ResetPasswordDTO dto);

    void assignRoles(Long id, AssignRolesDTO dto);

    void updateStatus(Long id, UserStatusDTO dto);
}
