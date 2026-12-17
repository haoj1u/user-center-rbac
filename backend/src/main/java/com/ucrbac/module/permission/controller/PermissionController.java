package com.ucrbac.module.permission.controller;

import com.ucrbac.common.R;
import com.ucrbac.common.annotation.OperationLog;
import com.ucrbac.module.permission.dto.PermissionSaveDTO;
import com.ucrbac.module.permission.service.PermissionService;
import com.ucrbac.module.permission.vo.PermissionTreeVO;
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

@Tag(name = "系统管理-权限")
@RestController
@RequestMapping("/system/permissions")
@RequiredArgsConstructor
public class PermissionController {

    private final PermissionService permissionService;

    @Operation(summary = "权限树（目录/菜单/按钮/接口）")
    @PreAuthorize("hasAuthority('system:permission:list')")
    @GetMapping("/tree")
    public R<List<PermissionTreeVO>> tree() {
        return R.ok(permissionService.tree());
    }

    @Operation(summary = "新增权限节点")
    @OperationLog(module = "权限管理", action = "新增权限节点")
    @PreAuthorize("hasAuthority('system:permission:create')")
    @PostMapping
    public R<Long> create(@Valid @RequestBody PermissionSaveDTO dto) {
        return R.ok(permissionService.create(dto));
    }

    @Operation(summary = "编辑权限节点")
    @OperationLog(module = "权限管理", action = "编辑权限节点")
    @PreAuthorize("hasAuthority('system:permission:update')")
    @PutMapping("/{id}")
    public R<Void> update(@PathVariable Long id, @Valid @RequestBody PermissionSaveDTO dto) {
        permissionService.update(id, dto);
        return R.ok();
    }

    @Operation(summary = "删除权限节点（存在子节点时拒绝）")
    @OperationLog(module = "权限管理", action = "删除权限节点")
    @PreAuthorize("hasAuthority('system:permission:delete')")
    @DeleteMapping("/{id}")
    public R<Void> delete(@PathVariable Long id) {
        permissionService.delete(id);
        return R.ok();
    }
}
