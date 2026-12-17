package com.ucrbac.module.user.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ucrbac.common.BizException;
import com.ucrbac.common.PageResult;
import com.ucrbac.common.PageUtils;
import com.ucrbac.common.ResultCode;
import com.ucrbac.module.role.entity.SysRole;
import com.ucrbac.module.role.mapper.SysRoleMapper;
import com.ucrbac.module.user.constant.UserConstants;
import com.ucrbac.module.user.dto.AssignRolesDTO;
import com.ucrbac.module.user.dto.ResetPasswordDTO;
import com.ucrbac.module.user.dto.UserCreateDTO;
import com.ucrbac.module.user.dto.UserQuery;
import com.ucrbac.module.user.dto.UserStatusDTO;
import com.ucrbac.module.user.dto.UserUpdateDTO;
import com.ucrbac.module.user.entity.SysUser;
import com.ucrbac.module.user.enums.Gender;
import com.ucrbac.module.user.enums.UserStatus;
import com.ucrbac.module.user.mapper.SysUserMapper;
import com.ucrbac.module.user.mapper.SysUserRoleMapper;
import com.ucrbac.module.user.service.UserService;
import com.ucrbac.module.user.vo.UserVO;
import com.ucrbac.security.PermissionRevoker;
import com.ucrbac.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final SysUserMapper userMapper;
    private final SysUserRoleMapper userRoleMapper;
    private final SysRoleMapper roleMapper;
    private final PasswordEncoder passwordEncoder;
    private final PermissionRevoker permissionRevoker;

    @Override
    public PageResult<UserVO> page(UserQuery query) {
        Page<SysUser> page = userMapper.selectPage(PageUtils.of(query.page(), query.size()),
                Wrappers.<SysUser>lambdaQuery()
                        .like(StringUtils.hasText(query.username()), SysUser::getUsername, trim(query.username()))
                        .like(StringUtils.hasText(query.nickname()), SysUser::getNickname, trim(query.nickname()))
                        .like(StringUtils.hasText(query.phone()), SysUser::getPhone, trim(query.phone()))
                        .eq(query.status() != null, SysUser::getStatus, query.status())
                        .orderByDesc(SysUser::getId));
        return PageResult.of(page, this::toVO);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long create(UserCreateDTO dto) {
        String username = dto.username().trim();
        String phone = trimToNull(dto.phone());
        String email = trimToNull(dto.email());
        checkUnique(username, phone, email, null);
        List<Long> roleIds = validateRoleIds(dto.roleIds());

        SysUser user = new SysUser();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(dto.password()));
        user.setNickname(trimToNull(dto.nickname()));
        user.setPhone(phone);
        user.setEmail(email);
        user.setGender(dto.gender() == null ? Gender.UNKNOWN : dto.gender());
        user.setBirthday(dto.birthday());
        user.setSignature(trimToNull(dto.signature()));
        user.setStatus(dto.status() == null ? UserStatus.ENABLED : dto.status());
        user.setPermVersion(0);
        userMapper.insert(user);

        if (!roleIds.isEmpty()) {
            userRoleMapper.insertBatch(user.getId(), roleIds);
        }
        return user.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(Long id, UserUpdateDTO dto) {
        SysUser user = requireUser(id);
        String phone = trimToNull(dto.phone());
        String email = trimToNull(dto.email());
        checkUnique(null, phone, email, id);

        UserStatus newStatus = dto.status() == null ? user.getStatus() : dto.status();
        if (newStatus == UserStatus.DISABLED && id.equals(SecurityUtils.currentUserId())) {
            throw new BizException("不能禁用当前登录账号");
        }
        Gender gender = dto.gender() == null ? Gender.UNKNOWN : dto.gender();

        userMapper.update(null, Wrappers.<SysUser>lambdaUpdate()
                .eq(SysUser::getId, id)
                .set(SysUser::getNickname, trimToNull(dto.nickname()))
                .set(SysUser::getPhone, phone)
                .set(SysUser::getEmail, email)
                .set(SysUser::getGender, gender.getValue())
                .set(SysUser::getBirthday, dto.birthday())
                .set(SysUser::getSignature, trimToNull(dto.signature()))
                .set(SysUser::getStatus, newStatus.getValue())
                .set(SysUser::getUpdatedAt, LocalDateTime.now()));

        if (newStatus == UserStatus.DISABLED && user.getStatus() != UserStatus.DISABLED) {
            permissionRevoker.revoke(id);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        SysUser user = requireUser(id);
        if (id.equals(SecurityUtils.currentUserId())) {
            throw new BizException("不能删除当前登录账号");
        }
        if (UserConstants.BUILTIN_ADMIN_USERNAME.equals(user.getUsername())) {
            throw new BizException("内置管理员账号不可删除");
        }
        // 先失效会话再逻辑删除（权限版本号只会更新未删除的行）
        permissionRevoker.revoke(id);
        userMapper.deleteById(id);
        userRoleMapper.deleteByUserId(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void resetPassword(Long id, ResetPasswordDTO dto) {
        requireUser(id);
        userMapper.update(null, Wrappers.<SysUser>lambdaUpdate()
                .eq(SysUser::getId, id)
                .set(SysUser::getPassword, passwordEncoder.encode(dto.newPassword()))
                .set(SysUser::getUpdatedAt, LocalDateTime.now()));
        permissionRevoker.revoke(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void assignRoles(Long id, AssignRolesDTO dto) {
        requireUser(id);
        List<Long> roleIds = validateRoleIds(dto.roleIds());
        userRoleMapper.deleteByUserId(id);
        if (!roleIds.isEmpty()) {
            userRoleMapper.insertBatch(id, roleIds);
        }
        permissionRevoker.revoke(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateStatus(Long id, UserStatusDTO dto) {
        SysUser user = requireUser(id);
        if (user.getStatus() == dto.status()) {
            return;
        }
        boolean disabling = dto.status() == UserStatus.DISABLED;
        if (disabling && id.equals(SecurityUtils.currentUserId())) {
            throw new BizException("不能禁用当前登录账号");
        }
        userMapper.update(null, Wrappers.<SysUser>lambdaUpdate()
                .eq(SysUser::getId, id)
                .set(SysUser::getStatus, dto.status().getValue())
                .set(SysUser::getUpdatedAt, LocalDateTime.now()));
        if (disabling) {
            permissionRevoker.revoke(id);
        }
    }

    private SysUser requireUser(Long id) {
        SysUser user = userMapper.selectById(id);
        if (user == null) {
            throw new BizException(ResultCode.NOT_FOUND.getCode(), "用户不存在");
        }
        return user;
    }

    private List<Long> validateRoleIds(List<Long> roleIds) {
        List<Long> ids = roleIds == null ? List.of() : roleIds.stream()
                .filter(Objects::nonNull).distinct().toList();
        if (!ids.isEmpty()) {
            Long count = roleMapper.selectCount(Wrappers.<SysRole>lambdaQuery().in(SysRole::getId, ids));
            if (count == null || count != ids.size()) {
                throw new BizException("存在无效的角色");
            }
        }
        return ids;
    }

    private void checkUnique(String username, String phone, String email, Long excludeId) {
        if (username != null) {
            Long count = userMapper.selectCount(Wrappers.<SysUser>lambdaQuery()
                    .eq(SysUser::getUsername, username)
                    .ne(excludeId != null, SysUser::getId, excludeId));
            if (count != null && count > 0) {
                throw new BizException("用户名已存在");
            }
        }
        if (phone != null) {
            Long count = userMapper.selectCount(Wrappers.<SysUser>lambdaQuery()
                    .eq(SysUser::getPhone, phone)
                    .ne(excludeId != null, SysUser::getId, excludeId));
            if (count != null && count > 0) {
                throw new BizException("手机号已被使用");
            }
        }
        if (email != null) {
            Long count = userMapper.selectCount(Wrappers.<SysUser>lambdaQuery()
                    .apply("lower(email) = lower({0})", email)
                    .ne(excludeId != null, SysUser::getId, excludeId));
            if (count != null && count > 0) {
                throw new BizException("邮箱已被使用");
            }
        }
    }

    private UserVO toVO(SysUser user) {
        UserVO vo = new UserVO();
        vo.setId(user.getId());
        vo.setUsername(user.getUsername());
        vo.setNickname(user.getNickname());
        vo.setPhone(user.getPhone());
        vo.setEmail(user.getEmail());
        vo.setGender(user.getGender());
        vo.setBirthday(user.getBirthday());
        vo.setSignature(user.getSignature());
        vo.setStatus(user.getStatus());
        vo.setRoleIds(userRoleMapper.selectRoleIdsByUserId(user.getId()));
        vo.setRoles(userMapper.selectRoleCodesByUserId(user.getId()));
        vo.setLastLoginAt(user.getLastLoginAt());
        vo.setLastLoginIp(user.getLastLoginIp());
        vo.setCreatedAt(user.getCreatedAt());
        return vo;
    }

    private static String trim(String value) {
        return value == null ? null : value.trim();
    }

    private static String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
