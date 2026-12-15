# AGENTS.md

个人中心 + RBAC 权限控制项目。本文件是给协作者（含 AI）的强制约定，动手前先读一遍。

## 1. 结构与技术栈

```
user-center-rbac/
├── backend/    Spring Boot 3.5.16 · JDK 21 · MyBatis-Plus 3.5.19 · PostgreSQL · Redis · Flyway
├── frontend/   Vite 8 · Vue 3.5 · TypeScript · Element Plus · Pinia · vue-router
└── AGENTS.md
```

- 后端包根：`com.ucrbac`，业务按 `module/<domain>/{controller,service,mapper,entity,dto,vo}` 分包。
- 后端 context-path 固定 `/api`，端口 8080；前端 5173，`/api` 由 Vite 代理到后端。
- 依赖版本锁定在 `backend/pom.xml` 与 `frontend/package.json`，**新增依赖前先说明理由**，不要随手升级 Spring Boot / Element Plus 大版本。

## 2. 后端约定

1. **响应体**：Controller 一律返回 `R<T>`，分页返回 `PageResult<T>`；禁止直接返回实体或 `Map`。
2. **异常**：业务失败抛 `BizException`（message 面向用户），交给 `GlobalExceptionHandler`；禁止在 Controller 里 try-catch 吞异常，禁止把堆栈透给前端。
3. **校验**：入参用 `jakarta.validation` 注解 + `@Valid`，错误提示写中文；不要手写 if 判空替代校验注解。
4. **分层**：
   - Controller 只做参数接收 / 权限注解 / 调用 Service，不写业务逻辑、不直接调用 Mapper；
   - Service 接口 + Impl，事务注解只加在 Impl 的写方法上：`@Transactional(rollbackFor = Exception.class)`；
   - Mapper 只做数据访问，复杂 SQL 写 XML 或 `@Select`，**不返回 VO**。
5. **实体**：`@TableName("sys_xxx")`，主键 `@TableId(type = IdType.AUTO)`；`created_at/updated_at` 由数据库默认值与 `MetaObjectHandler` 维护，业务代码不手写时间。
6. **逻辑删除**：`deleted` 0/1，统一用 MP 的 `@TableLogic`；手写 SQL 必须带 `deleted = 0`。
7. **枚举**：数据库用 `SMALLINT` 存码值，Java 侧 `implements IEnum` + `@EnumValue` + `@JsonValue`，禁止在代码里写 `1/2/3` 魔法数字（如 `type`、`status`、`gender`、`data_scope`）。
8. **权限**：接口权限码与 `sys_permission.code` 严格一致，注解写法：
   ```java
   @PreAuthorize("hasAuthority('system:user:create')")
   ```
   新增接口必须同步在 `sys_permission` 里登记（按钮 type=3 / 接口 type=4），否则前端拿不到入口。
9. **数据库变更**：只允许新增 `V{n}__{desc}.sql` 到 `backend/src/main/resources/db/migration`，**禁止修改已执行的脚本**；不写 `spring.jpa.hibernate.ddl-auto`、不手改线上表。
10. **令牌**：access token 15 分钟、refresh token 7 天；权限或状态变更时自增 `sys_user.perm_version` 使旧令牌失效。Redis key 统一 `auth:` 前缀。
11. **密码**：只用 `BCryptPasswordEncoder`，任何日志、响应体都不得出现密码或哈希。
12. **配置**：`application.yml` 不入库（已 git 忽略），仓库里只维护 `application-example.yml`。改配置项时同步更新示例文件；**禁止把真实数据库地址、账号密码、JWT 密钥提交到仓库**。项目不部署，不写部署脚本 / docker-compose。

## 3. 前端约定

1. **请求**：统一走 `src/utils/request.ts`，禁止在组件里直接 `axios`；接口函数集中在 `src/api/*.ts` 并带返回类型。
2. **权限**：按钮级用 `v-if="userStore.hasPermission('system:user:create')"`；路由级由后端菜单驱动。
3. **TypeScript**：`tsconfig` 开启了 `erasableSyntaxOnly`，**禁止 `enum` / `namespace` / 构造函数参数属性**，常量用 `as const` 对象 + `typeof` 取类型。
4. **组件**：文件名 PascalCase，页面统一 `views/<模块>/index.vue`；Element Plus 组件由 unplugin 按需引入，不需要手动 `import`。
5. **样式**：`scss` + BEM 命名，区块内 `<style scoped lang="scss">`；颜色、尺寸走 `:root` 上的 CSS 变量（见 `src/styles/index.scss`），禁止散落硬编码色值。
6. **布局风格**：保持简洁明亮后台风——侧栏纯文字 logo、无页面大标题头、右上角只放昵称文字，不加头像。

## 4. 提交前必须验证

```bash
# 后端：必须 BUILD SUCCESS
cd backend && mvn -B -DskipTests package

# 前端：必须构建通过（含 vue-tsc 类型检查）
cd frontend && npm run build
```

- 启动依赖：PostgreSQL、Redis；首次运行先 `cp backend/src/main/resources/application-example.yml backend/src/main/resources/application.yml` 并填写实际连接信息。
- 数据库表结构与初始数据由 Flyway 在启动时自动执行，**不要手工建表**；若库里已有手工建的表，按 `application.yml` 中 `baseline-version` 注释处理，避免 V2 重复执行。
- 接口文档：`http://localhost:8080/api/swagger-ui.html`。

## 5. 协作约定

- 改动尽量小且聚焦，不做顺手重构；确需重构先说明影响面。
- 提交信息短句中文，说明「做了什么」，不写 `update` / `fix bug` 这类无信息量内容。
- 不擅自引入新框架、UI 库、脚手架；不动 `.workbuddy/` 目录。
- 内置账号 `admin / Admin@123456` 仅用于本地开发。
