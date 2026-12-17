package com.ucrbac.module.permission.service.impl;

import com.ucrbac.module.permission.entity.SysPermission;
import com.ucrbac.module.permission.enums.PermissionType;
import com.ucrbac.module.permission.mapper.SysPermissionMapper;
import com.ucrbac.module.permission.service.PermissionService;
import com.ucrbac.security.TokenStore;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PermissionServiceImpl implements PermissionService {

    private final SysPermissionMapper permissionMapper;
    private final TokenStore tokenStore;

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
}
