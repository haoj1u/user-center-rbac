-- =============================================================================
-- V2 初始化数据：角色、权限树、内置管理员
-- 管理员初始密码见 AGENTS.md（首次登录后请立即修改）
-- =============================================================================

INSERT INTO sys_role (code, name, data_scope, sort, status, remark)
VALUES ('SUPER_ADMIN', '超级管理员', 1, 1, 1, '拥有全部权限，内置角色不可删除'),
       ('ADMIN', '管理员', 2, 2, 1, '负责用户与角色日常维护'),
       ('USER', '普通用户', 3, 3, 1, '仅可访问个人中心');

-- 权限树：目录(1) / 菜单(2) / 按钮(3) / 接口(4)
INSERT INTO sys_permission (id, parent_id, type, code, name, path, component, icon, method, sort, visible, status)
VALUES (1, 0, 1, NULL, '系统管理', '/system', NULL, 'Setting', NULL, 90, 1, 1),
       (2, 1, 2, 'system:user:list', '用户管理', '/system/user', 'system/user/index', 'User', NULL, 1, 1, 1),
       (3, 2, 3, 'system:user:create', '新增用户', NULL, NULL, NULL, NULL, 1, 1, 1),
       (4, 2, 3, 'system:user:update', '编辑用户', NULL, NULL, NULL, NULL, 2, 1, 1),
       (5, 2, 3, 'system:user:delete', '删除用户', NULL, NULL, NULL, NULL, 3, 1, 1),
       (6, 2, 3, 'system:user:reset-password', '重置密码', NULL, NULL, NULL, NULL, 4, 1, 1),
       (7, 2, 3, 'system:user:assign-role', '分配角色', NULL, NULL, NULL, NULL, 5, 1, 1),
       (8, 1, 2, 'system:role:list', '角色管理', '/system/role', 'system/role/index', 'Avatar', NULL, 2, 1, 1),
       (9, 8, 3, 'system:role:create', '新增角色', NULL, NULL, NULL, NULL, 1, 1, 1),
       (10, 8, 3, 'system:role:update', '编辑角色', NULL, NULL, NULL, NULL, 2, 1, 1),
       (11, 8, 3, 'system:role:delete', '删除角色', NULL, NULL, NULL, NULL, 3, 1, 1),
       (12, 8, 3, 'system:role:assign-permission', '分配权限', NULL, NULL, NULL, NULL, 4, 1, 1),
       (13, 1, 2, 'system:permission:list', '权限管理', '/system/permission', 'system/permission/index', 'Grid', NULL, 3, 1, 1),
       (14, 13, 3, 'system:permission:create', '新增权限', NULL, NULL, NULL, NULL, 1, 1, 1),
       (15, 13, 3, 'system:permission:update', '编辑权限', NULL, NULL, NULL, NULL, 2, 1, 1),
       (16, 13, 3, 'system:permission:delete', '删除权限', NULL, NULL, NULL, NULL, 3, 1, 1),
       (17, 1, 2, 'system:log:login', '登录日志', '/system/login-log', 'system/log/login/index', 'Document', NULL, 4, 1, 1),
       (18, 1, 2, 'system:log:operation', '操作日志', '/system/operation-log', 'system/log/operation/index', 'Tickets', NULL, 5, 1, 1),
       (19, 0, 2, 'dashboard:view', '首页', '/dashboard', 'dashboard/index', 'Odometer', NULL, 1, 1, 1),
       (20, 0, 2, 'profile:view', '个人中心', '/profile', 'profile/index', 'UserFilled', NULL, 2, 1, 1),
       (21, 20, 3, 'profile:update', '修改资料', NULL, NULL, NULL, NULL, 1, 1, 1),
       (22, 20, 3, 'profile:change-password', '修改密码', NULL, NULL, NULL, NULL, 2, 1, 1);

-- 手动指定主键后需要把自增序列推到最大值，否则后续插入会主键冲突
SELECT setval(pg_get_serial_sequence('sys_permission', 'id'), (SELECT max(id) FROM sys_permission));

-- 内置管理员：admin / Admin@123456（BCrypt）
INSERT INTO sys_user (id, username, password, nickname, email, status, perm_version)
VALUES (1, 'admin', '$2a$10$Zs/E6OI6tAH3d6N2GRyjHe4E7GlypaDaXMW.YwxvMngfByH5qwySy', '超级管理员', 'admin@example.com', 1, 0);
SELECT setval(pg_get_serial_sequence('sys_user', 'id'), (SELECT max(id) FROM sys_user));

INSERT INTO sys_user_role (user_id, role_id)
VALUES (1, (SELECT id FROM sys_role WHERE code = 'SUPER_ADMIN'));

-- 超级管理员：全部权限
INSERT INTO sys_role_permission (role_id, permission_id)
SELECT (SELECT id FROM sys_role WHERE code = 'SUPER_ADMIN'), id FROM sys_permission;

-- 管理员：除权限管理/操作日志外的全部权限
INSERT INTO sys_role_permission (role_id, permission_id)
SELECT (SELECT id FROM sys_role WHERE code = 'ADMIN'), id
FROM sys_permission
WHERE id NOT IN (13, 14, 15, 16, 18);

-- 普通用户：首页 + 个人中心
INSERT INTO sys_role_permission (role_id, permission_id)
SELECT (SELECT id FROM sys_role WHERE code = 'USER'), id
FROM sys_permission
WHERE id IN (19, 20, 21, 22);
