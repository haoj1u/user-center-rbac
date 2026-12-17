package com.ucrbac.module.role.constant;

import java.util.Set;

/**
 * 内置角色编码。这些角色由初始化数据创建，不允许删除，也不允许修改其权限集合。
 */
public final class RoleConstants {

    public static final String SUPER_ADMIN = "SUPER_ADMIN";
    public static final String ADMIN = "ADMIN";
    public static final String USER = "USER";

    /** 内置角色：不可删除 */
    public static final Set<String> BUILTIN_CODES = Set.of(SUPER_ADMIN, ADMIN, USER);

    private RoleConstants() {
    }
}
