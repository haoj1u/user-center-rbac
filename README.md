# user-center-rbac

个人中心 + RBAC 权限控制（Spring Boot 3.5 + Vue 3）。

## 技术栈

| 端 | 技术 |
|---|---|
| 后端 | JDK 21 · Spring Boot 3.5.16 · Spring Security · MyBatis-Plus 3.5.19 · PostgreSQL · Redis · Flyway |
| 前端 | Vite 8 · Vue 3.5 · TypeScript · Element Plus · Pinia · vue-router |
| 认证 | JWT（access 15m / refresh 7d，Redis 存储，支持主动失效与单账号互踢） |

## 目录

```
backend/    Spring Boot 应用（context-path: /api，端口 8080）
frontend/   Vue 3 + Element Plus（端口 5173，/api 代理到后端）
AGENTS.md   项目协作与编码约定
```

## 本地启动

前置：JDK 21、Maven 3.9、Node 22、PostgreSQL、Redis。

仓库只带配置示例，`application.yml` 已被 git 忽略，首次拉取后先复制一份：

```bash
# 1. 生成并修改本地配置（数据库地址/库名/账号密码）
cp backend/src/main/resources/application-example.yml backend/src/main/resources/application.yml
# 编辑 backend/src/main/resources/application.yml

# 2. 启动后端（默认 8080，context-path /api）
cd backend && mvn spring-boot:run

# 3. 启动前端（默认 5173，/api 代理到 8080）
cd frontend && npm i && npm run dev
```

Flyway 开关、`baseline-on-migrate`、`baseline-version` 都在 `application.yml` 里有注释：
库是空的就保持默认（自动建表 + 种子数据）；已手工建过表则按注释调整 `baseline-version` 避免 V2 重复插入。

内置账号：`admin / Admin@123456`（仅本地开发）。
接口文档：<http://localhost:8080/api/swagger-ui.html>

## 进度

- [x] 批次1 工程骨架、依赖、建表与种子数据、前端脚手架
- [x] 批次2 安全基座：登录 / 刷新 / 登出 / JWT 过滤器 / 当前用户信息与菜单
- [x] 批次3 RBAC：用户、角色、权限 CRUD 与分配，`@PreAuthorize` 接口鉴权
- [x] 批次4 个人中心：资料读写、改密；操作日志 AOP；登录/操作日志查询
- [x] 批次5 前端页面：动态路由/菜单、用户/角色/权限/日志/个人中心
