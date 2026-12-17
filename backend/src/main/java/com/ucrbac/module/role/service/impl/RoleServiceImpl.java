package com.ucrbac.module.role.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ucrbac.common.BizException;
import com.ucrbac.common.PageResult;
import com.ucrbac.common.PageUtils;
import com.ucrbac.common.ResultCode;
import com.ucrbac.common.enums.EnableStatus;
import com.ucrbac.module.permission.entity.SysPermission;
import com.ucrbac.module.permission.mapper.SysPermissionMapper;
import com.ucrbac.module.role.constant.RoleConstants;
import com.ucrbac.module.role.dto.AssignPermissionsDTO;
import com.ucrbac.module.role.dto.RoleCreateDTO;
import com.ucrbac.module.role.dto.RoleQuery;
import com.ucrbac.module.role.dto.RoleUpdateDTO;
import com.ucrbac.module.role.entity.SysRole;
import com.ucrbac.module.role.mapper.SysRoleMapper;
import com.ucrbac.module.role.mapper.SysRolePermissionMapper;
import com.ucrbac.module.role.service.RoleService;
import com.ucrbac.module.role.vo.RoleOptionVO;
import com.ucrbac.module.role.vo.RoleVO;
import com.ucrbac.module.user.mapper.SysUserMapper;
import com.ucrbac.security.PermissionRevoker;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class RoleServiceImpl implements RoleService {

    private final SysRoleMapper roleMapper;
    private final SysRolePermissionMapper rolePermissionMapper;
    private final SysPermissionMapper permissionMapper;
    private final SysUserMapper userMapper;
    private final PermissionRevoker permissionRevoker;

    @Override
    public PageResult<RoleVO> page(RoleQuery query) {
        String keyword = query.keyword() == null ? null : query.keyword().trim();
        Page<SysRole> page = roleMapper.selectPage(PageUtils.of(query.page(), query.size()),
                Wrappers.<SysRole>lambdaQuery()
                        .and(StringUtils.hasText(keyword), w -> w
                                .like(SysRole::getCode, keyword)
                                .or()
                                .like(SysRole::getName, keyword))
                        .eq(query.status() != null, SysRole::getStatus, query.status())
                        .orderByAsc(SysRole::getSort)
                        .orderByAsc(SysRole::getId));
        return PageResult.of(page, this::toVO);
    }

    @Override
    public List<RoleOptionVO> listOptions() {
        return roleMapper.selectList(Wrappers.<SysRole>lambdaQuery()
                        .eq(SysRole::getStatus, EnableStatus.ENABLED)
                        .orderByAsc(SysRole::getSort)
                        .orderByAsc(SysRole::getId))
                .stream()
                .map(role -> new RoleOptionVO(role.getId(), role.getCode(), role.getName()))
                .toList();
    }

    @Override
    public RoleVO detail(Long id) {
        SysRole role = requireRole(id);
        RoleVO vo = toVO(role);
        vo.setPermissionIds(rolePermissionMapper.selectPermissionIdsByRoleId(id));
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long create(RoleCreateDTO dto) {
        String code = dto.code().trim();
        Long count = roleMapper.selectCount(Wrappers.<SysRole>lambdaQuery().eq(SysRole::getCode, code));
        if (count != null && count > 0) {
            throw new BizException("角色编码已存在");
        }
        SysRole role = new SysRole();
        role.setCode(code);
        role.setName(dto.name().trim());
        role.setDataScope(dto.dataScope());
        role.setSort(dto.sort() == null ? 0 : dto.sort());
        role.setRemark(trimToNull(dto.remark()));
        role.setStatus(dto.status() == null ? EnableStatus.ENABLED : dto.status());
        roleMapper.insert(role);
        return role.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(Long id, RoleUpdateDTO dto) {
        SysRole role = requireRole(id);
        EnableStatus newStatus = dto.status();
        roleMapper.update(null, Wrappers.<SysRole>lambdaUpdate()
                .eq(SysRole::getId, id)
                .set(SysRole::getName, dto.name().trim())
                .set(SysRole::getDataScope, dto.dataScope().getValue())
                .set(SysRole::getSort, dto.sort() == null ? 0 : dto.sort())
                .set(SysRole::getRemark, trimToNull(dto.remark()))
                .set(SysRole::getStatus, newStatus.getValue())
                .set(SysRole::getUpdatedAt, LocalDateTime.now()));

        if (role.getStatus() == EnableStatus.ENABLED && newStatus == EnableStatus.DISABLED) {
            // 禁用角色后，持有该角色的用户立即失去对应权限
            permissionRevoker.revokeAll(userMapper.selectUserIdsByRoleId(id));
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        SysRole role = requireRole(id);
        if (RoleConstants.BUILTIN_CODES.contains(role.getCode())) {
            throw new BizException("内置角色不可删除");
        }
        List<Long> userIds = userMapper.selectUserIdsByRoleId(id);
        if (!userIds.isEmpty()) {
            throw new BizException("该角色已分配给用户，请先解除分配");
        }
        roleMapper.deleteById(id);
        rolePermissionMapper.deleteByRoleId(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void assignPermissions(Long id, AssignPermissionsDTO dto) {
        SysRole role = requireRole(id);
        if (RoleConstants.SUPER_ADMIN.equals(role.getCode())) {
            throw new BizException("内置超级管理员角色不可修改权限");
        }
        List<Long> ids = dto.permissionIds().stream()
                .filter(Objects::nonNull)
                .distinct()
                .toList();
        if (!ids.isEmpty()) {
            Long count = permissionMapper.selectCount(Wrappers.<SysPermission>lambdaQuery().in(SysPermission::getId, ids));
            if (count == null || count != ids.size()) {
                throw new BizException("存在无效的权限");
            }
        }
        rolePermissionMapper.deleteByRoleId(id);
        if (!ids.isEmpty()) {
            rolePermissionMapper.insertBatch(id, ids);
        }
        // 权限集合变化，持有该角色的用户会话立即失效
        permissionRevoker.revokeAll(userMapper.selectUserIdsByRoleId(id));
    }

    private SysRole requireRole(Long id) {
        SysRole role = roleMapper.selectById(id);
        if (role == null) {
            throw new BizException(ResultCode.NOT_FOUND.getCode(), "角色不存在");
        }
        return role;
    }

    private RoleVO toVO(SysRole role) {
        RoleVO vo = new RoleVO();
        vo.setId(role.getId());
        vo.setCode(role.getCode());
        vo.setName(role.getName());
        vo.setDataScope(role.getDataScope());
        vo.setSort(role.getSort());
        vo.setStatus(role.getStatus());
        vo.setRemark(role.getRemark());
        vo.setCreatedAt(role.getCreatedAt());
        return vo;
    }

    private static String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
