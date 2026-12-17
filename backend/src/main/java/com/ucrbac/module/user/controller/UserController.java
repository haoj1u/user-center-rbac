package com.ucrbac.module.user.controller;

import com.ucrbac.common.PageResult;
import com.ucrbac.common.R;
import com.ucrbac.common.annotation.OperationLog;
import com.ucrbac.module.user.dto.AssignRolesDTO;
import com.ucrbac.module.user.dto.ResetPasswordDTO;
import com.ucrbac.module.user.dto.UserCreateDTO;
import com.ucrbac.module.user.dto.UserQuery;
import com.ucrbac.module.user.dto.UserStatusDTO;
import com.ucrbac.module.user.dto.UserUpdateDTO;
import com.ucrbac.module.user.service.UserService;
import com.ucrbac.module.user.vo.UserVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "系统管理-用户")
@RestController
@RequestMapping("/system/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @Operation(summary = "用户分页列表")
    @PreAuthorize("hasAuthority('system:user:list')")
    @GetMapping
    public R<PageResult<UserVO>> page(UserQuery query) {
        return R.ok(userService.page(query));
    }

    @Operation(summary = "新增用户")
    @OperationLog(module = "用户管理", action = "新增用户")
    @PreAuthorize("hasAuthority('system:user:create')")
    @PostMapping
    public R<Long> create(@Valid @RequestBody UserCreateDTO dto) {
        return R.ok(userService.create(dto));
    }

    @Operation(summary = "编辑用户")
    @OperationLog(module = "用户管理", action = "编辑用户")
    @PreAuthorize("hasAuthority('system:user:update')")
    @PutMapping("/{id}")
    public R<Void> update(@PathVariable Long id, @Valid @RequestBody UserUpdateDTO dto) {
        userService.update(id, dto);
        return R.ok();
    }

    @Operation(summary = "删除用户（逻辑删除）")
    @OperationLog(module = "用户管理", action = "删除用户")
    @PreAuthorize("hasAuthority('system:user:delete')")
    @DeleteMapping("/{id}")
    public R<Void> delete(@PathVariable Long id) {
        userService.delete(id);
        return R.ok();
    }

    @Operation(summary = "重置密码（会强制该用户重新登录）")
    @OperationLog(module = "用户管理", action = "重置密码")
    @PreAuthorize("hasAuthority('system:user:reset-password')")
    @PutMapping("/{id}/password")
    public R<Void> resetPassword(@PathVariable Long id, @Valid @RequestBody ResetPasswordDTO dto) {
        userService.resetPassword(id, dto);
        return R.ok();
    }

    @Operation(summary = "分配角色（全量覆盖）")
    @OperationLog(module = "用户管理", action = "分配角色")
    @PreAuthorize("hasAuthority('system:user:assign-role')")
    @PutMapping("/{id}/roles")
    public R<Void> assignRoles(@PathVariable Long id, @Valid @RequestBody AssignRolesDTO dto) {
        userService.assignRoles(id, dto);
        return R.ok();
    }

    @Operation(summary = "启用/禁用用户")
    @OperationLog(module = "用户管理", action = "启用/禁用用户")
    @PreAuthorize("hasAuthority('system:user:update')")
    @PutMapping("/{id}/status")
    public R<Void> updateStatus(@PathVariable Long id, @Valid @RequestBody UserStatusDTO dto) {
        userService.updateStatus(id, dto);
        return R.ok();
    }
}
