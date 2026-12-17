package com.ucrbac.module.auth.service;

import com.ucrbac.module.auth.dto.LoginRequest;
import com.ucrbac.module.auth.vo.MenuVO;
import com.ucrbac.module.auth.vo.TokenVO;
import com.ucrbac.module.auth.vo.UserInfoVO;
import com.ucrbac.security.LoginUser;

import java.util.List;

public interface AuthService {

    TokenVO login(LoginRequest request, String clientIp, String userAgent);

    TokenVO refresh(String refreshToken);

    void logout(LoginUser loginUser);

    UserInfoVO me(LoginUser loginUser);

    List<MenuVO> menus(LoginUser loginUser);
}
