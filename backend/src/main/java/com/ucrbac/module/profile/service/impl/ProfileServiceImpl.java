package com.ucrbac.module.profile.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.ucrbac.common.BizException;
import com.ucrbac.common.ResultCode;
import com.ucrbac.module.profile.dto.ChangePasswordDTO;
import com.ucrbac.module.profile.dto.ProfileUpdateDTO;
import com.ucrbac.module.profile.service.ProfileService;
import com.ucrbac.module.user.entity.SysUser;
import com.ucrbac.module.user.enums.Gender;
import com.ucrbac.module.user.mapper.SysUserMapper;
import com.ucrbac.security.PermissionRevoker;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class ProfileServiceImpl implements ProfileService {

    private final SysUserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final PermissionRevoker permissionRevoker;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(Long userId, ProfileUpdateDTO dto) {
        requireUser(userId);
        String phone = trimToNull(dto.phone());
        String email = trimToNull(dto.email());
        checkUnique(phone, email, userId);
        Gender gender = dto.gender() == null ? Gender.UNKNOWN : dto.gender();

        userMapper.update(null, Wrappers.<SysUser>lambdaUpdate()
                .eq(SysUser::getId, userId)
                .set(SysUser::getNickname, trimToNull(dto.nickname()))
                .set(SysUser::getPhone, phone)
                .set(SysUser::getEmail, email)
                .set(SysUser::getAvatar, trimToNull(dto.avatar()))
                .set(SysUser::getGender, gender.getValue())
                .set(SysUser::getBirthday, dto.birthday())
                .set(SysUser::getSignature, trimToNull(dto.signature()))
                .set(SysUser::getUpdatedAt, LocalDateTime.now()));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void changePassword(Long userId, ChangePasswordDTO dto) {
        SysUser user = requireUser(userId);
        if (!passwordEncoder.matches(dto.oldPassword(), user.getPassword())) {
            throw new BizException("原密码不正确");
        }
        if (dto.oldPassword().equals(dto.newPassword())) {
            throw new BizException("新密码不能与原密码相同");
        }
        userMapper.update(null, Wrappers.<SysUser>lambdaUpdate()
                .eq(SysUser::getId, userId)
                .set(SysUser::getPassword, passwordEncoder.encode(dto.newPassword()))
                .set(SysUser::getUpdatedAt, LocalDateTime.now()));
        // 改密后所有旧令牌立即失效，需重新登录
        permissionRevoker.revoke(userId);
    }

    private SysUser requireUser(Long userId) {
        SysUser user = userMapper.selectById(userId);
        if (user == null) {
            throw new BizException(ResultCode.UNAUTHORIZED.getCode(), "用户不存在或已被删除");
        }
        return user;
    }

    private void checkUnique(String phone, String email, Long selfId) {
        if (phone != null) {
            Long count = userMapper.selectCount(Wrappers.<SysUser>lambdaQuery()
                    .eq(SysUser::getPhone, phone)
                    .ne(SysUser::getId, selfId));
            if (count != null && count > 0) {
                throw new BizException("手机号已被使用");
            }
        }
        if (email != null) {
            Long count = userMapper.selectCount(Wrappers.<SysUser>lambdaQuery()
                    .apply("lower(email) = lower({0})", email)
                    .ne(SysUser::getId, selfId));
            if (count != null && count > 0) {
                throw new BizException("邮箱已被使用");
            }
        }
    }

    private static String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
