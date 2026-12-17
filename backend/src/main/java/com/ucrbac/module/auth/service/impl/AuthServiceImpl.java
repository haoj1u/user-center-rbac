package com.ucrbac.module.auth.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.ucrbac.common.BizException;
import com.ucrbac.common.ResultCode;
import com.ucrbac.config.JwtProperties;
import com.ucrbac.module.auth.dto.LoginRequest;
import com.ucrbac.module.auth.service.AuthService;
import com.ucrbac.module.auth.vo.MenuVO;
import com.ucrbac.module.auth.vo.TokenVO;
import com.ucrbac.module.auth.vo.UserInfoVO;
import com.ucrbac.module.log.entity.SysLoginLog;
import com.ucrbac.module.log.mapper.SysLoginLogMapper;
import com.ucrbac.module.permission.entity.SysPermission;
import com.ucrbac.module.permission.service.PermissionService;
import com.ucrbac.module.user.entity.SysUser;
import com.ucrbac.module.user.enums.UserStatus;
import com.ucrbac.module.user.mapper.SysUserMapper;
import com.ucrbac.security.JwtTokenProvider;
import com.ucrbac.security.LoginUser;
import com.ucrbac.security.TokenStore;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private static final int LOGIN_SUCCESS = 1;
    private static final int LOGIN_FAILURE = 0;

    private final SysUserMapper userMapper;
    private final SysLoginLogMapper loginLogMapper;
    private final PermissionService permissionService;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;
    private final TokenStore tokenStore;
    private final JwtProperties jwtProperties;

    /**
     * 登录：不开启整体事务 —— 失败日志必须落库（不能被回滚），登录本身也没有多表写入需要原子性。
     */
    @Override
    public TokenVO login(LoginRequest request, String clientIp, String userAgent) {
        String username = request.username().trim();
        SysUser user = userMapper.selectOne(
                Wrappers.<SysUser>lambdaQuery().eq(SysUser::getUsername, username));

        if (user == null || !passwordEncoder.matches(request.password(), user.getPassword())) {
            saveLoginLog(user == null ? null : user.getId(), username, clientIp, userAgent,
                    LOGIN_FAILURE, "用户名或密码错误");
            throw new BizException("用户名或密码错误");
        }
        if (user.getStatus() != UserStatus.ENABLED) {
            saveLoginLog(user.getId(), username, clientIp, userAgent, LOGIN_FAILURE, "账号已禁用");
            throw new BizException("账号已被禁用，请联系管理员");
        }

        TokenVO token = issueToken(user);
        LocalDateTime now = LocalDateTime.now();
        userMapper.update(null, Wrappers.<SysUser>lambdaUpdate()
                .eq(SysUser::getId, user.getId())
                .set(SysUser::getLastLoginAt, now)
                .set(SysUser::getLastLoginIp, clientIp)
                .set(SysUser::getUpdatedAt, now));
        saveLoginLog(user.getId(), username, clientIp, userAgent, LOGIN_SUCCESS, "登录成功");
        return token;
    }

    @Override
    public TokenVO refresh(String refreshToken) {
        TokenStore.RefreshInfo refreshInfo = tokenStore.findRefresh(refreshToken);
        if (refreshInfo == null) {
            throw new BizException(ResultCode.UNAUTHORIZED.getCode(), "登录已失效，请重新登录");
        }
        TokenStore.SessionInfo session = tokenStore.findSession(refreshInfo.sid());
        if (session == null || !refreshToken.equals(session.refreshToken())) {
            throw new BizException(ResultCode.UNAUTHORIZED.getCode(), "登录已失效，请重新登录");
        }
        SysUser user = userMapper.selectById(refreshInfo.userId());
        if (user == null || user.getStatus() != UserStatus.ENABLED) {
            tokenStore.clearSession(refreshInfo.sid());
            throw new BizException(ResultCode.UNAUTHORIZED.getCode(), "账号不可用，请重新登录");
        }
        // 刷新令牌一次性使用：轮换后旧刷新令牌立即作废
        tokenStore.deleteRefresh(refreshToken);
        return issueToken(user);
    }

    @Override
    public void logout(LoginUser loginUser) {
        if (loginUser == null) {
            return;
        }
        Duration remaining = Duration.between(Instant.now(), loginUser.expiresAt());
        tokenStore.revoke(loginUser.sid(), loginUser.jti(), remaining);
    }

    @Override
    public UserInfoVO me(LoginUser loginUser) {
        SysUser user = userMapper.selectById(loginUser.userId());
        if (user == null) {
            throw new BizException(ResultCode.UNAUTHORIZED.getCode(), "用户不存在或已被删除");
        }
        UserInfoVO vo = new UserInfoVO();
        vo.setId(user.getId());
        vo.setUsername(user.getUsername());
        vo.setNickname(user.getNickname());
        vo.setAvatar(user.getAvatar());
        vo.setPhone(user.getPhone());
        vo.setEmail(user.getEmail());
        vo.setGender(user.getGender());
        vo.setBirthday(user.getBirthday());
        vo.setSignature(user.getSignature());
        vo.setRoles(userMapper.selectRoleCodesByUserId(user.getId()));
        vo.setPermissions(permissionService.listCodes(user.getId(), user.getPermVersion()));
        return vo;
    }

    @Override
    public List<MenuVO> menus(LoginUser loginUser) {
        return buildMenuTree(permissionService.listMenus(loginUser.userId()));
    }

    private TokenVO issueToken(SysUser user) {
        TokenStore.SessionRef session = tokenStore.createSession(
                user.getId(), user.getUsername(), user.getPermVersion());
        String accessToken = jwtTokenProvider.createAccessToken(
                user.getId(), user.getUsername(), user.getPermVersion(), session.sid());
        return new TokenVO(accessToken, session.refreshToken(), jwtProperties.accessTtl().toSeconds());
    }

    private void saveLoginLog(Long userId, String username, String clientIp, String userAgent,
                              int success, String message) {
        SysLoginLog logEntity = new SysLoginLog();
        logEntity.setUserId(userId);
        logEntity.setUsername(username);
        logEntity.setIp(clientIp);
        logEntity.setUserAgent(userAgent);
        logEntity.setSuccess(success);
        logEntity.setMessage(message);
        loginLogMapper.insert(logEntity);
    }

    /**
     * 把平铺的菜单节点组装成树：父节点不在结果集中的节点按根节点处理。
     */
    private List<MenuVO> buildMenuTree(List<SysPermission> permissions) {
        Map<Long, MenuVO> nodeMap = new LinkedHashMap<>();
        for (SysPermission permission : permissions) {
            nodeMap.put(permission.getId(), toMenuVO(permission));
        }
        List<MenuVO> roots = new ArrayList<>();
        for (MenuVO node : nodeMap.values()) {
            MenuVO parent = node.getParentId() == null ? null : nodeMap.get(node.getParentId());
            if (parent != null && !parent.getId().equals(node.getId())) {
                parent.getChildren().add(node);
            } else {
                roots.add(node);
            }
        }
        return roots;
    }

    private MenuVO toMenuVO(SysPermission permission) {
        MenuVO vo = new MenuVO();
        vo.setId(permission.getId());
        vo.setParentId(permission.getParentId());
        vo.setType(permission.getType());
        vo.setCode(permission.getCode());
        vo.setName(permission.getName());
        vo.setPath(permission.getPath());
        vo.setComponent(permission.getComponent());
        vo.setIcon(permission.getIcon());
        vo.setSort(permission.getSort());
        return vo;
    }
}
