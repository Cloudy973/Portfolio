# 养老中心管理系统 · OldCenter

面向养老机构的业务管理系统，Java SE 实现、控制台交互，数据持久化到 MySQL。

## 架构

经典三层结构，菜单驱动的控制台应用：

```
Main（菜单与流程控制）
  └── Service ── 业务规则、事务编排
        └── DAO（接口 + impl）── SQL 组装与结果映射
              └── JDBCUtil ── 原生 JDBC 连接、PreparedStatement 复用
```

实体类（`entity`）与数据库表一一对应，常量与状态码集中在 `common/Common.java`。

## 业务模块

- **用户与权限**：管理员 / 健康管家两种角色，菜单按角色下发
- **客户档案**：自理老人、护理老人，性别与类型用状态码区分
- **房间与床位**：床位状态分空闲 / 有人 / 外出，支持换床与统计
- **入住与退住**：正常退住、死亡退住、保留床位三种退住类型
- **护理**：护理级别、护理项目、护理记录
- **审批**：提交 / 同意 / 拒绝三态流转
- **其他**：健康管家、菜单管理、报表与数据审计

## 目录结构

```
OldCenter/
├── center/
│   ├── lib/                  # 依赖 jar（mysql-connector-j）
│   └── src/com/neusoft/
│       ├── Main.java         # 入口，菜单与业务流程
│       ├── common/           # 常量、状态码、数据库配置
│       ├── controller/       # 控制器
│       ├── dao/ + dao/impl/  # 数据访问层
│       ├── entity/           # 实体类
│       ├── service/ + impl/  # 业务层
│       ├── test/             # 各模块的手动验证类
│       └── util/JDBCUtil.java
├── sql/                      # 建表、迁移、回滚与演示数据脚本
└── OldCenter.iml
```

## 数据库

`sql/` 下按序号组织脚本，执行顺序即文件名顺序：

| 脚本 | 作用 |
| --- | --- |
| `04_user_role_menu.sql` | 用户、角色、菜单基础表 |
| `05_migrate_bed_status.sql` | 床位状态字段迁移（含 `_rollback`） |
| `06_data_audit.sql` | 数据审计 |
| `07_fix_orphan_data.sql` | 修复孤儿数据 |
| `08_room_and_demo_beds.sql` | 房间与演示床位（含 `_rollback`） |
| `09_nurserecord.sql` | 护理记录表 |
| `10_seed_nursing_demo.sql` | 护理演示数据（含 `_rollback`） |
| `11_fix_building_606.sql` | 楼栋数据修正 |

## 运行

1. 在 MySQL 中创建 `center` 库，按序号执行 `sql/` 下的脚本。
2. 修改 `center/src/com/neusoft/common/Common.java` 中的 `DB_USER` / `DB_PASSWORD` / `DB_URL`，换成自己的数据库凭据。
3. 编译并运行：

```powershell
# 编译
$src = Get-ChildItem center/src -Recurse -Filter *.java | ForEach-Object { $_.FullName }
javac -encoding UTF-8 -d out $src

# 运行（Windows 用分号分隔 classpath）
java -cp "out;center/lib/mysql-connector-j-8.0.31.jar" com.neusoft.Main
```

> 源码为 UTF-8 编码。若控制台中文显示异常，可在运行时加 `-Dfile.encoding=UTF-8`。

## 注意

- `Common.java` 中的 `DB_PASSWORD` 为占位值，运行前请替换；真实密码不要提交到仓库。
- `src/com/neusoft/test/` 下是各模块的手动验证类，供开发阶段逐项核对功能，不属于自动化测试。
