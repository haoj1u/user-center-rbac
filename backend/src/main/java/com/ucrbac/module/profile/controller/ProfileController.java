package com.ucrbac.module.profile.controller;

import com.ucrbac.common.R;
import com.ucrbac.common.annotation.OperationLog;
import com.ucrbac.module.auth.service.AuthService;
import com.ucrbac.module.auth.vo.UserInfoVO;
import com.ucrbac.module.profile.dto.ChangePasswordDTO;
import com.ucrbac.module.profile.dto.ProfileUpdateDTO;
import com.ucrbac.module.profile.service.ProfileService;
import com.ucrbac.security.LoginUser;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "个人中心")
@RestController
@RequestMapping("/profile")
@RequiredArgsConstructor
public class ProfileController {

    private final AuthService authService;
    private final ProfileService profileService;

    @Operation(summary = "当前用户资料")
    @PreAuthorize("hasAuthority('profile:view')")
    @GetMapping
    public R<UserInfoVO> get(@AuthenticationPrincipal LoginUser loginUser) {
        return R.ok(authService.me(loginUser));
    }

    @Operation(summary = "修改个人资料")
    @PreAuthorize("hasAuthority('profile:update')")
    @OperationLog(module = "个人中心", action = "修改资料")
    @PutMapping
    public R<Void> update(@AuthenticationPrincipal LoginUser loginUser, @Valid @RequestBody ProfileUpdateDTO dto) {
        profileService.update(loginUser.userId(), dto);
        return R.ok();
    }

    @Operation(summary = "修改密码（成功后需重新登录）")
    @PreAuthorize("hasAuthority('profile:change-password')")
    @OperationLog(module = "个人中心", action = "修改密码")
    @PutMapping("/password")
    public R<Void> changePassword(@AuthenticationPrincipal LoginUser loginUser,
                                  @Valid @RequestBody ChangePasswordDTO dto) {
        profileService.changePassword(loginUser.userId(), dto);
        return R.ok();
    }
}
