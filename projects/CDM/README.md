# 东软居民健康管理慢病干预平台 · CDM

面向基层医疗卫生机构的慢性病管理平台，采用前后端分离架构：后端基于 Spring Boot + MyBatis-Plus + MySQL，前端基于 Vue 3 + Vite + Element Plus + ECharts。覆盖居民档案、体征监测与预警、健康报告、趋势分析、干预随访、转诊协同和统计报表等业务。

## 技术栈

| 层 | 技术 |
| --- | --- |
| 后端 | Spring Boot 4.2.0 · MyBatis-Plus 3.5.18 · MySQL 8 · JDK 17 · Maven |
| 前端 | Vue 3 · Vite 8 · Vue Router · Element Plus · ECharts · axios |
| 数据库 | MySQL 8（`cdm` 库，共 14 张业务表） |

## 目录结构

```
CDM/
├── cdm.sql          # 数据库建表与演示数据脚本（14 张表）
├── metrics-pro/     # Spring Boot 后端（端口 8080）
│   ├── pom.xml
│   ├── mvnw / mvnw.cmd
│   └── src/main/java/com/neusoft/metricspro/
│       ├── controller/   # workbench / residents / bodyMetrics / reports / intervention / referral
│       ├── service/      # 业务接口与实现
│       ├── dao/          # MyBatis-Plus Mapper
│       └── entity/       # 与数据库表对应的实体类
└── vue-CDM/         # Vue 3 前端
    ├── package.json
    └── src/
        ├── pages/        # 登录、工作台、居民档案、体征监测、健康报告、趋势分析、干预服务、转诊协同、统计报表
        ├── components/   # 体征、用药、病史、生活方式等通用卡片组件
        ├── router/       # 路由（/login 与 /home 嵌套路由）
        └── utils/        # ECharts 配置与演示数据
```

## 功能模块

- **工作台**：待办任务、待处置预警、重点居民概览
- **我的居民**：居民档案详情与编辑、疾病史、用药记录、生活方式、健康画像
- **体征监测**：血压/血糖等体征录入、趋势图、三级预警与处置
- **健康报告**：报告列表、结构化提取结果校对、报告原件查看
- **趋势分析**：健康指标趋势、随访事件、月度达标率
- **干预服务**：干预计划、方案调整、随访任务、依从性统计、新建随访
- **转诊协同**：转诊申请、转诊单列表与详情、会诊记录、转诊统计
- **统计报表**：区域慢病管理驾驶舱（病种构成、分层分布、机构规范管理率排名等）

## 快速开始

### 1. 初始化数据库

```bash
mysql -u root -p -e "CREATE DATABASE IF NOT EXISTS cdm DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;"
mysql -u root -p cdm < cdm.sql
```

### 2. 启动后端

数据库连接默认使用 `localhost:3306/cdm`，账号 `root`、空密码，可通过环境变量覆盖（或直接修改 `metrics-pro/src/main/resources/application.yaml`）：

| 环境变量 | 默认值 |
| --- | --- |
| `DB_USERNAME` | `root` |
| `DB_PASSWORD` | 空 |
| `DB_URL` | `jdbc:mysql://localhost:3306/cdm?...` |

```bash
cd metrics-pro
./mvnw spring-boot:run      # Windows: mvnw.cmd spring-boot:run
# 后端默认监听 http://localhost:8080
```

### 3. 启动前端

```bash
cd vue-CDM
npm install
npm run dev
```

> 前端页面中的接口地址目前指向 `http://localhost:8080`，部署到其他地址时需同步修改各页面中的 `BASE_URL`。

## 配置与安全说明

- 数据库账号密码已改为环境变量占位符，仓库中不保存真实凭据。
- `node_modules/`、`dist/`、`target/`、`.idea/` 等构建与 IDE 产物未纳入仓库，由根目录 `.gitignore` 统一忽略。
- `cdm.sql` 包含建表语句与演示数据，可用于本地还原完整数据库。
