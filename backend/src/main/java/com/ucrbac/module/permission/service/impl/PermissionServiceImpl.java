package com.ucrbac.module.permission.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.ucrbac.common.BizException;
import com.ucrbac.common.ResultCode;
import com.ucrbac.common.enums.EnableStatus;
import com.ucrbac.module.permission.dto.PermissionSaveDTO;
import com.ucrbac.module.permission.entity.SysPermission;
import com.ucrbac.module.permission.enums.PermissionType;
import com.ucrbac.module.permission.mapper.SysPermissionMapper;
import com.ucrbac.module.permission.service.PermissionService;
import com.ucrbac.module.permission.vo.PermissionTreeVO;
import com.ucrbac.module.user.mapper.SysUserMapper;
import com.ucrbac.security.PermissionRevoker;
import com.ucrbac.security.TokenStore;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.regex.Pattern;

@Service
@RequiredArgsConstructor
public class PermissionServiceImpl implements PermissionService {

    /** 权限标识格式：小写字母/数字/中划线，冒号分段，至少两段（如 system:user:list） */
    private static final Pattern CODE_PATTERN = Pattern.compile("^[a-z][a-z0-9-]*(:[a-z][a-z0-9-]*)+$");
    private static final Set<String> HTTP_METHODS = Set.of("GET", "POST", "PUT", "DELETE", "PATCH");
    private static final int SHOWN = 1;
    private static final int HIDDEN = 0;

    private final SysPermissionMapper permissionMapper;
    private final SysUserMapper userMapper;
    private final TokenStore tokenStore;
    private final PermissionRevoker permissionRevoker;

    @Override
    public List<String> listCodes(Long userId, Integer permVersion) {
        List<String> cached = tokenStore.getCachedPermissions(userId, permVersion);
        if (cached != null) {
            return cached;
        }
        List<String> codes = permissionMapper.selectPermissionCodesByUserId(userId);
        tokenStore.cachePermissions(userId, permVersion, codes);
        return codes;
    }

    @Override
    public List<SysPermission> listMenus(Long userId) {
        List<Integer> menuTypes = List.of(PermissionType.DIR.getValue(), PermissionType.MENU.getValue());
        return permissionMapper.selectVisibleMenusByUserId(userId, menuTypes);
    }

    @Override
    public List<PermissionTreeVO> tree() {
        List<SysPermission> all = permissionMapper.selectList(Wrappers.<SysPermission>lambdaQuery()
                .orderByAsc(SysPermission::getParentId)
                .orderByAsc(SysPermission::getSort)
                .orderByAsc(SysPermission::getId));
        Map<Long, PermissionTreeVO> nodeMap = new LinkedHashMap<>();
        for (SysPermission permission : all) {
            nodeMap.put(permission.getId(), toTreeVO(permission));
        }
        List<PermissionTreeVO> roots = new ArrayList<>();
        for (PermissionTreeVO node : nodeMap.values()) {
            PermissionTreeVO parent = node.getParentId() == null ? null : nodeMap.get(node.getParentId());
            if (parent != null && !parent.getId().equals(node.getId())) {
                parent.getChildren().add(node);
            } else {
                roots.add(node);
            }
        }
        return roots;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long create(PermissionSaveDTO dto) {
        validate(dto, null);
        SysPermission permission = new SysPermission();
        permission.setParentId(parentIdOf(dto));
        permission.setType(dto.type());
        permission.setName(dto.name().trim());
        permission.setCode(trimToNull(dto.code()));
        permission.setPath(trimToNull(dto.path()));
        permission.setComponent(trimToNull(dto.component()));
        permission.setIcon(trimToNull(dto.icon()));
        permission.setMethod(resolveMethod(dto));
        permission.setSort(dto.sort() == null ? 0 : dto.sort());
        permission.setVisible(dto.visible() == null ? SHOWN : dto.visible());
        permission.setStatus(dto.status() == null ? EnableStatus.ENABLED : dto.status());
        permissionMapper.insert(permission);
        return permission.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(Long id, PermissionSaveDTO dto) {
        SysPermission existing = requirePermission(id);
        validate(dto, id);

        Long newParentId = parentIdOf(dto);
        String newCode = trimToNull(dto.code());
        String newMethod = resolveMethod(dto);
        EnableStatus newStatus = dto.status() == null ? existing.getStatus() : dto.status();
        Integer newVisible = dto.visible() == null ? existing.getVisible() : dto.visible();
        Integer newSort = dto.sort() == null ? existing.getSort() : dto.sort();

        permissionMapper.update(null, Wrappers.<SysPermission>lambdaUpdate()
                .eq(SysPermission::getId, id)
                .set(SysPermission::getParentId, newParentId)
                .set(SysPermission::getType, dto.type().getValue())
                .set(SysPermission::getName, dto.name().trim())
                .set(SysPermission::getCode, newCode)
                .set(SysPermission::getPath, trimToNull(dto.path()))
                .set(SysPermission::getComponent, trimToNull(dto.component()))
                .set(SysPermission::getIcon, trimToNull(dto.icon()))
                .set(SysPermission::getMethod, newMethod)
                .set(SysPermission::getSort, newSort)
                .set(SysPermission::getVisible, newVisible)
                .set(SysPermission::getStatus, newStatus.getValue())
                .set(SysPermission::getUpdatedAt, LocalDateTime.now()));

        boolean authzChanged = existing.getType() != dto.type()
                || !Objects.equals(existing.getCode(), newCode)
                || !Objects.equals(existing.getParentId(), newParentId)
                || existing.getStatus() != newStatus;
        if (authzChanged) {
            permissionRevoker.revokeAll(userMapper.selectUserIdsByPermissionId(id));
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        requirePermission(id);
        Long children = permissionMapper.selectCount(Wrappers.<SysPermission>lambdaQuery()
                .eq(SysPermission::getParentId, id));
        if (children != null && children > 0) {
            throw new BizException("存在子节点，请先删除子节点");
        }
        List<Long> affectedUsers = userMapper.selectUserIdsByPermissionId(id);
        // sys_role_permission.permission_id 外键 ON DELETE CASCADE，删除节点会同步清理角色授权
        permissionMapper.deleteById(id);
        permissionRevoker.revokeAll(affectedUsers);
    }

    private void validate(PermissionSaveDTO dto, Long selfId) {
        Long parentId = parentIdOf(dto);
        String code = trimToNull(dto.code());
        String path = trimToNull(dto.path());
        String component = trimToNull(dto.component());
        String method = trimToNull(dto.method());

        if (parentId < 0) {
            throw new BizException("父级权限不正确");
        }
        if (parentId != 0) {
            if (parentId.equals(selfId)) {
                throw new BizException("父级权限不能是自身");
            }
            SysPermission parent = permissionMapper.selectById(parentId);
            if (parent == null) {
                throw new BizException("父级权限不存在");
            }
            if (parent.getType() == PermissionType.BUTTON || parent.getType() == PermissionType.API) {
                throw new BizException("按钮/接口类型下不能再挂子节点");
            }
            ensureNoCycle(selfId, parentId);
        }

        switch (dto.type()) {
            case DIR -> {
                if (path == null) {
                    throw new BizException("目录必须填写路由路径");
                }
                if (code != null) {
                    throw new BizException("目录不需要权限标识");
                }
                if (component != null) {
                    throw new BizException("目录不需要组件路径");
                }
            }
            case MENU -> {
                validateCode(code, selfId);
                if (path == null) {
                    throw new BizException("菜单必须填写路由路径");
                }
                if (component == null) {
                    throw new BizException("菜单必须填写组件路径");
                }
            }
            case BUTTON -> {
                validateCode(code, selfId);
                if (path != null || component != null) {
                    throw new BizException("按钮不应填写路由路径或组件路径");
                }
            }
            case API -> {
                validateCode(code, selfId);
                if (method == null || !HTTP_METHODS.contains(method.toUpperCase())) {
                    throw new BizException("接口必须填写合法请求方法（GET/POST/PUT/DELETE/PATCH）");
                }
            }
        }
        if (dto.type() != PermissionType.API && method != null) {
            throw new BizException("只有接口类型需要填写请求方法");
        }
        if (path != null) {
            Long count = permissionMapper.selectCount(Wrappers.<SysPermission>lambdaQuery()
                    .eq(SysPermission::getPath, path)
                    .in(SysPermission::getType, PermissionType.DIR.getValue(), PermissionType.MENU.getValue())
                    .ne(selfId != null, SysPermission::getId, selfId));
            if (count != null && count > 0) {
                throw new BizException("路由路径已被其他目录/菜单使用");
            }
        }
        if (dto.visible() != null && dto.visible() != SHOWN && dto.visible() != HIDDEN) {
            throw new BizException("显示状态只能为 1（显示）或 0（隐藏）");
        }
    }

    private void validateCode(String code, Long selfId) {
        if (code == null) {
            throw new BizException("请填写权限标识");
        }
        if (!CODE_PATTERN.matcher(code).matches()) {
            throw new BizException("权限标识格式应为小写字母/数字/中划线并用冒号分隔（如 system:user:list）");
        }
        Long count = permissionMapper.selectCount(Wrappers.<SysPermission>lambdaQuery()
                .eq(SysPermission::getCode, code)
                .ne(selfId != null, SysPermission::getId, selfId));
        if (count != null && count > 0) {
            throw new BizException("权限标识已存在");
        }
    }

    /** 向上回溯父链，防止把节点挂到自己的后代下形成环 */
    private void ensureNoCycle(Long selfId, Long parentId) {
        if (selfId == null) {
            return;
        }
        Long cursor = parentId;
        int guard = 0;
        while (cursor != null && cursor != 0 && guard++ < 100) {
            if (cursor.equals(selfId)) {
                throw new BizException("不能将节点挂到自己的子节点下");
            }
            SysPermission node = permissionMapper.selectById(cursor);
            cursor = node == null ? null : node.getParentId();
        }
    }

    private SysPermission requirePermission(Long id) {
        SysPermission permission = permissionMapper.selectById(id);
        if (permission == null) {
            throw new BizException(ResultCode.NOT_FOUND.getCode(), "权限节点不存在");
        }
        return permission;
    }

    private static Long parentIdOf(PermissionSaveDTO dto) {
        return dto.parentId() == null ? 0L : dto.parentId();
    }

    private static String resolveMethod(PermissionSaveDTO dto) {
        if (dto.type() != PermissionType.API) {
            return null;
        }
        String method = trimToNull(dto.method());
        return method == null ? null : method.toUpperCase();
    }

    private PermissionTreeVO toTreeVO(SysPermission permission) {
        PermissionTreeVO vo = new PermissionTreeVO();
        vo.setId(permission.getId());
        vo.setParentId(permission.getParentId());
        vo.setType(permission.getType());
        vo.setCode(permission.getCode());
        vo.setName(permission.getName());
        vo.setPath(permission.getPath());
        vo.setComponent(permission.getComponent());
        vo.setIcon(permission.getIcon());
        vo.setMethod(permission.getMethod());
        vo.setSort(permission.getSort());
        vo.setVisible(permission.getVisible());
        vo.setStatus(permission.getStatus());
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
