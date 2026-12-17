# 个人作品集 · Portfolio

这里收录了我的三个个人项目，覆盖 **前后端分离的全栈系统** 和 **Java SE 控制台应用** 两种形态，用来展示我在 Vue 3、Spring Boot、MyBatis-Plus、JDBC/MySQL 方面的实践。

| 项目 | 形态 | 技术栈 | 一句话介绍 |
| --- | --- | --- | --- |
| [慢病管理平台 · CDM](./projects/CDM) | 前后端分离全栈 | Spring Boot 4 · MyBatis-Plus · MySQL · Vue 3 · Element Plus · ECharts | 面向基层慢病管理场景的居民健康管理平台，含体征监测预警、健康报告、趋势分析、干预随访与转诊协同 |
| [食刻校园 · eatwhat](./projects/eatwhat) | 前后端分离全栈 | Spring Boot 3 · MyBatis · MySQL · Vue 3 · Docker | 校园美食转盘点单与积分商城平台，含用户端与管理后台 |
| [养老中心管理系统 · OldCenter](./projects/OldCenter) | Java SE 应用 | Java · JDBC · MySQL · 三层架构 | 养老机构床位、入住、护理、退住等业务流程的控制台管理系统 |

---

## 目录结构

```
Portfolio/
├── projects/
│   ├── CDM/           # 慢病管理平台（Spring Boot 后端 + Vue 3 前端 + MySQL 脚本）
│   ├── eatwhat/       # 食刻校园（Spring Boot 后端 + Vue 3 前端）
│   └── OldCenter/     # 养老中心管理系统（Java SE + JDBC + MySQL）
├── .gitignore
├── LICENSE
└── README.md
```

各项目均为独立可运行单元，进入对应目录后按该项目 README 的说明启动即可。

---

## 1. 慢病管理平台 · CDM

面向社区卫生/基层医疗卫生机构的「东软居民健康管理慢病干预平台」，前后端分离实现：后端 Spring Boot + MyBatis-Plus 提供 REST 接口，前端 Vue 3 + Element Plus + ECharts 构建管理端界面，MySQL 8 持久化 14 张业务表。

**后端**（`projects/CDM/metrics-pro`）

- Spring Boot 4.2.0 / JDK 17，MyBatis-Plus 3.5.18，MySQL 8，默认监听 `8080`
- 接口分组：`/workbench`（工作台、待办、预警处置）、`/residents`（居民档案、疾病史、用药、生活方式、随访、变更记录）、`/bodyMetrics`（体征、趋势、评估）、`/reports`（健康报告与报告项校对）、`/intervention`（干预计划、随访任务、依从性）、`/referral`（转诊单、会诊、统计）
- 数据库连接支持环境变量覆盖（`DB_USERNAME`、`DB_PASSWORD`、`DB_URL`），真实凭据不落库
- 数据库脚本 `cdm.sql` 包含建表语句与演示数据

**前端**（`projects/CDM/vue-CDM`）

- Vue 3 + Vite + Vue Router + Element Plus + ECharts + axios
- 登录页 + 工作台：待办任务、重点居民、待处置预警
- 我的居民：居民档案与编辑、健康画像、病史/用药/生活方式
- 体征监测：体征录入、血压趋势图、三级预警处置
- 健康报告：报告列表、结构化提取校对、报告原件
- 趋势分析：健康指标趋势、随访事件、月度达标率
- 干预服务：干预计划与方案调整、随访任务、依从性、新建随访
- 转诊协同：转诊申请、转诊单详情、会诊记录、转诊统计
- 统计报表：区域慢病管理驾驶舱（病种构成、分层分布、机构排名等）

```bash
# 1. 导入数据库
mysql -u root -p -e "CREATE DATABASE IF NOT EXISTS cdm DEFAULT CHARACTER SET utf8mb4;"
mysql -u root -p cdm < projects/CDM/cdm.sql

# 2. 启动后端（默认 http://localhost:8080）
cd projects/CDM/metrics-pro
./mvnw spring-boot:run        # Windows: mvnw.cmd spring-boot:run

# 3. 启动前端
cd projects/CDM/vue-CDM
npm install
npm run dev
```

> 前端接口地址目前硬编码为 `http://localhost:8080`，部署到其他地址时需同步修改各页面中的 `BASE_URL`；详细说明见 [`projects/CDM/README.md`](./projects/CDM/README.md)。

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
