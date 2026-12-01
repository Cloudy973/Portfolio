# 食刻校园 · eatwhat

校园场景的「吃什么」决策 + 点单 + 积分商城平台，前后端分离，含用户端与管理后台。

## 组成

| 部分 | 目录 | 技术栈 |
| --- | --- | --- |
| 后端 API | `src/` | Spring Boot 3.3.5 · JDK 17 · MyBatis · MySQL 8 |
| 前端 SPA | `frontend/eatwhat_食刻校园前端/` | Vue 3 · Vite · Vue Router · axios |
| 部署 | `deploy/`、`docker-compose.yml`、`scripts/` | Docker · Nginx · cloudflared |

## 后端

- 分层：`controller` → `mapper` → 资源层，统一响应封装 `common/Api`，全局跨域 `config/WebConfig`
- 接口分组：
  - `PlatformController` — 用户端（美食、店铺、收藏、打卡、积分、礼品兑换）
  - `AdminController` — 管理端，校验 `X-User-Id` 对应用户 `role=ADMIN`
  - `HealthController` — 健康检查 `GET /health`
- 服务地址 `http://localhost:8081/api`，配置支持环境变量覆盖（`DB_PASSWORD`、`SERVER_PORT`、`DB_URL` 等）
- 数据库脚本：
  - `src/main/resources/schema.sql` — 建表
  - `src/main/resources/demo-data.sql` — 演示数据（15 家店铺 / 93 道美食 / 5 件礼品，固定 ID + `INSERT IGNORE` 可重复执行）
  - `src/main/resources/migration-profile-checkin.sql` — 头像与打卡记录的增量迁移

```powershell
$env:DB_PASSWORD='你的MySQL密码'
mvn spring-boot:run
```

首次运行前，先在 MySQL 中执行 `schema.sql`，再按需执行 `demo-data.sql`。管理员账号通过数据库设置：

```sql
UPDATE `user` SET role='ADMIN' WHERE username='你的管理员用户名';
```

## 前端

- axios 统一封装在 `src/api/index.js`，默认请求同源 `/api/v1`；开发/预览时由 Vite 把 `/api` 代理到 `http://127.0.0.1:8081`
- 用户端：美食转盘（随机推荐）、美食列表与详情、店铺详情、收藏、打卡、积分与积分记录、排行榜、礼品商城、兑换记录、个人中心
- 管理端：数据看板、店铺 / 美食 / 分类 / 用户 / 礼品 / 兑换管理
- 登录态存于 `localStorage`（`campusUser`），由路由守卫控制访问

```bash
cd frontend/eatwhat_食刻校园前端
npm install
npm run dev
```

需要指向其他后端时，在 `frontend/eatwhat_食刻校园前端/` 下新建 `.env.local` 设置 `VITE_API_BASE_URL`，或用环境变量 `BACKEND_ORIGIN` 修改代理目标。

## 部署

- **快速演示**：项目根目录起后端后运行 `.\scripts\share-public.cmd`，脚本会打包前端、起预览服务并开一条 Cloudflare 免费隧道，输出一个 `https://xxx.trycloudflare.com` 地址
- **长期部署**：用 `docker-compose.yml` 在服务器上起 MySQL + 后端 + Nginx
- 完整步骤、排错与安全说明见 [docs/DEPLOY.md](docs/DEPLOY.md)

> 建议分别注册普通用户与管理员账号，各自登录即可，无需来回改角色。

## 说明

`tools/cloudflared.exe` 为本地演示用的外部二进制，未包含在仓库中，需要时从 Cloudflare 官方渠道下载。
