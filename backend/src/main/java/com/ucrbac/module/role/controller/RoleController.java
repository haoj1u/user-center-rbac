package com.ucrbac.module.role.controller;

import com.ucrbac.common.PageResult;
import com.ucrbac.common.R;
import com.ucrbac.common.annotation.OperationLog;
import com.ucrbac.module.role.dto.AssignPermissionsDTO;
import com.ucrbac.module.role.dto.RoleCreateDTO;
import com.ucrbac.module.role.dto.RoleQuery;
import com.ucrbac.module.role.dto.RoleUpdateDTO;
import com.ucrbac.module.role.service.RoleService;
import com.ucrbac.module.role.vo.RoleOptionVO;
import com.ucrbac.module.role.vo.RoleVO;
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

import java.util.List;

@Tag(name = "系统管理-角色")
@RestController
@RequestMapping("/system/roles")
@RequiredArgsConstructor
public class RoleController {

    private final RoleService roleService;

    @Operation(summary = "角色分页列表")
    @PreAuthorize("hasAuthority('system:role:list')")
    @GetMapping
    public R<PageResult<RoleVO>> page(RoleQuery query) {
        return R.ok(roleService.page(query));
    }

    @Operation(summary = "角色下拉选项（启用状态）")
    @PreAuthorize("hasAnyAuthority('system:role:list', 'system:user:list')")
    @GetMapping("/options")
    public R<List<RoleOptionVO>> options() {
        return R.ok(roleService.listOptions());
    }

    @Operation(summary = "角色详情（含权限 ID 集合）")
    @PreAuthorize("hasAuthority('system:role:list')")
    @GetMapping("/{id}")
    public R<RoleVO> detail(@PathVariable Long id) {
        return R.ok(roleService.detail(id));
    }

    @Operation(summary = "新增角色")
    @OperationLog(module = "角色管理", action = "新增角色")
    @PreAuthorize("hasAuthority('system:role:create')")
    @PostMapping
    public R<Long> create(@Valid @RequestBody RoleCreateDTO dto) {
        return R.ok(roleService.create(dto));
    }

    @Operation(summary = "编辑角色")
    @OperationLog(module = "角色管理", action = "编辑角色")
    @PreAuthorize("hasAuthority('system:role:update')")
    @PutMapping("/{id}")
    public R<Void> update(@PathVariable Long id, @Valid @RequestBody RoleUpdateDTO dto) {
        roleService.update(id, dto);
        return R.ok();
    }

    @Operation(summary = "删除角色（逻辑删除）")
    @OperationLog(module = "角色管理", action = "删除角色")
    @PreAuthorize("hasAuthority('system:role:delete')")
    @DeleteMapping("/{id}")
    public R<Void> delete(@PathVariable Long id) {
        roleService.delete(id);
        return R.ok();
    }

    @Operation(summary = "分配权限（全量覆盖）")
    @OperationLog(module = "角色管理", action = "分配权限")
    @PreAuthorize("hasAuthority('system:role:assign-permission')")
    @PutMapping("/{id}/permissions")
    public R<Void> assignPermissions(@PathVariable Long id, @Valid @RequestBody AssignPermissionsDTO dto) {
        roleService.assignPermissions(id, dto);
        return R.ok();
    }
}
