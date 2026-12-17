package com.ucrbac.module.auth.controller;

import com.ucrbac.common.R;
import com.ucrbac.common.WebUtils;
import com.ucrbac.module.auth.dto.LoginRequest;
import com.ucrbac.module.auth.dto.RefreshRequest;
import com.ucrbac.module.auth.service.AuthService;
import com.ucrbac.module.auth.vo.MenuVO;
import com.ucrbac.module.auth.vo.TokenVO;
import com.ucrbac.module.auth.vo.UserInfoVO;
import com.ucrbac.security.LoginUser;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "认证")
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @Operation(summary = "登录")
    @PostMapping("/login")
    public R<TokenVO> login(@Valid @RequestBody LoginRequest request, HttpServletRequest httpRequest) {
        return R.ok(authService.login(request,
                WebUtils.getClientIp(httpRequest), WebUtils.getUserAgent(httpRequest)));
    }

    @Operation(summary = "刷新访问令牌（刷新令牌一次性轮换）")
    @PostMapping("/refresh")
    public R<TokenVO> refresh(@Valid @RequestBody RefreshRequest request) {
        return R.ok(authService.refresh(request.refreshToken()));
    }

    @Operation(summary = "退出登录")
    @PostMapping("/logout")
    public R<Void> logout(@AuthenticationPrincipal LoginUser loginUser) {
        authService.logout(loginUser);
        return R.ok();
    }

    @Operation(summary = "当前用户信息与权限")
    @GetMapping("/me")
    public R<UserInfoVO> me(@AuthenticationPrincipal LoginUser loginUser) {
        return R.ok(authService.me(loginUser));
    }

    @Operation(summary = "当前用户菜单树")
    @GetMapping("/menus")
    public R<List<MenuVO>> menus(@AuthenticationPrincipal LoginUser loginUser) {
        return R.ok(authService.menus(loginUser));
    }
}
