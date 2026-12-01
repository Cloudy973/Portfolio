# 个人作品集 · Portfolio

这里收录了我的三个个人项目，覆盖 **前端单页应用**、**前后端分离的全栈系统** 和 **Java SE 桌面/控制台应用** 三种不同形态，用来展示我在 Vue 3、Spring Boot、JDBC/MySQL 方面的实践。

| 项目 | 形态 | 技术栈 | 一句话介绍 |
| --- | --- | --- | --- |
| [体检预约前端 · tijian1](./projects/tijian1) | 前端 SPA | Vue 3 · Vite · Element Plus · Vue Router | 面向体检/就医场景的移动端页面应用，含预约下单与报告查询完整流程 |
| [食刻校园 · eatwhat](./projects/eatwhat) | 前后端分离全栈 | Spring Boot 3 · MyBatis · MySQL · Vue 3 · Docker | 校园美食转盘点单与积分商城平台，含用户端与管理后台 |
| [养老中心管理系统 · OldCenter](./projects/OldCenter) | Java SE 应用 | Java · JDBC · MySQL · 三层架构 | 养老机构床位、入住、护理、退住等业务流程的控制台管理系统 |

---

## 目录结构

```
Portfolio/
├── projects/
│   ├── tijian1/       # 体检预约前端（Vue 3 + Vite）
│   ├── eatwhat/       # 食刻校园（Spring Boot 后端 + Vue 3 前端）
│   └── OldCenter/     # 养老中心管理系统（Java SE + JDBC + MySQL）
├── .gitignore
├── LICENSE
└── README.md
```

各项目均为独立可运行单元，进入对应目录后按该项目 README 的说明启动即可。

---

## 1. 体检预约前端 · tijian1

移动端风格的体检/就医页面应用，使用 Vue 3 + Vite 构建，UI 基于 Element Plus，路由由 Vue Router 的嵌套路由组织（`/home` 下挂载子页面，另有 `/login`、`/reg` 独立页）。

**已实现页面**

- 登录 / 注册
- 首页：金刚区入口、推荐医生、健康报告入口
- 医院列表、体检套餐列表
- 预约流程：选择套餐 → 选择日期 → 确认订单 → 预约结果
- 预约记录、体检报告列表与报告详情
- 个人中心

**要点**

- 统一布局组件（`Header.vue` / `Footer.vue` / `Menu.vue`）复用，页面切换只替换内容区
- 图片资源按业务分组放在 `src/img`，构建产物由 Vite 处理
- 通过 `@` 别名映射 `src` 目录，路由使用懒加载分包

```bash
cd projects/tijian1
npm install
npm run dev       # 开发
npm run build     # 打包
```

> 当前为纯前端实现，页面数据以本地静态数据为主；接入后端时替换 `src/page` 中的数据来源即可。

---

## 2. 食刻校园 · eatwhat

校园场景的「吃什么」决策 + 点单 + 积分商城平台，前后端分离，含普通用户端与管理后台两套界面。

**后端**（`projects/eatwhat`）

- Spring Boot 3.3.5 / JDK 17，MyBatis 持久层，MySQL 8 数据库
- 分层结构：`controller` → `mapper` → 资源层；统一响应封装（`Api`）、全局跨域配置（`WebConfig`）
- 接口分三组：`PlatformController`（用户端）、`AdminController`（管理端，校验 `X-User-Id` 对应用户 `role=ADMIN`）、`HealthController`（健康检查）
- 数据库脚本：`schema.sql` 建表、`demo-data.sql` 演示数据（15 家店铺 / 93 道美食 / 5 件礼品）、`migration-profile-checkin.sql` 增量迁移
- 配置支持环境变量覆盖（`DB_PASSWORD`、`SERVER_PORT` 等），密钥不落库

**前端**（`projects/eatwhat/frontend/eatwhat_食刻校园前端`）

- Vue 3 + Vite + Vue Router，axios 统一封装请求
- 用户端：美食转盘（随机推荐）、美食列表/详情、店铺详情、收藏、打卡、积分与积分记录、排行榜、礼品商城与兑换记录、个人中心
- 管理端：数据看板、店铺管理、美食管理、分类管理、用户管理、礼品管理、兑换管理
- 登录态存于 `localStorage`，由路由守卫控制页面访问权限

**部署**

- `docker-compose.yml` 一键起 MySQL + 后端 + Nginx
- `scripts/share-public.ps1` 可打包前端并通过 Cloudflare 隧道对外演示
- 完整部署说明见 [`projects/eatwhat/docs/DEPLOY.md`](./projects/eatwhat/docs/DEPLOY.md)

```bash
# 后端
cd projects/eatwhat
$env:DB_PASSWORD='你的MySQL密码'
mvn spring-boot:run            # http://localhost:8081/api

# 前端
cd projects/eatwhat/frontend/eatwhat_食刻校园前端
npm install && npm run dev
```

---

## 3. 养老中心管理系统 · OldCenter

面向养老机构的业务管理系统，Java SE 实现、控制台交互，数据持久化到 MySQL。

**架构**：经典的 Controller（`Main` 菜单驱动）→ Service → DAO（接口 + `impl` 实现）→ `JDBCUtil` 原生 JDBC 访问，实体类与数据库表一一对应。

**业务模块**

- 用户与角色权限（管理员 / 健康管家）
- 客户档案（自理老人 / 护理老人）
- 房间与床位管理（空闲 / 有人 / 外出三种状态）
- 入住、退住（正常退住 / 死亡退住 / 保留床位）
- 护理项目与护理记录、护理级别
- 健康管家、菜单、审批流（提交 / 同意 / 拒绝）
- 报表与数据审计

**数据库**：`sql/` 下按序号提供建表与迁移脚本（`04_user_role_menu.sql` 起），并配套回滚脚本与演示数据。

```bash
# 1. 在 MySQL 中创建 center 库并依次执行 sql/ 下的脚本
# 2. 修改 center/src/com/neusoft/common/Common.java 中的数据库账号密码
# 3. 编译运行
javac -encoding UTF-8 -d out $(Get-ChildItem center/src -Recurse -Filter *.java | % FullName)
java -cp "out;center/lib/mysql-connector-j-8.0.31.jar" com.neusoft.Main
```

> 运行前请把 `Common.java` 里的 `DB_PASSWORD` 换成自己的数据库密码，不要提交真实凭据。

---

## 关于

- 作者：Cloudy973
- 三个项目均为个人学习与课程实践作品，代码保留原始结构，便于对照实现思路
- 如需运行其中任意一个项目，优先阅读该项目目录下的 README

## License

[MIT](./LICENSE)
