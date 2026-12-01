-- ============================================================================
-- 东软颐养中心  04_user_role_menu.sql
-- 用途：按《数据库设计》1.3.3.1 / 1.3.3.5 / 1.3.3.6 / 1.3.3.7 建立
--       user / role / menu / rolemenu 四张表，并灌入初始数据
-- 幂等：全部使用 IF NOT EXISTS / INSERT IGNORE，可重复执行
-- 依赖：center 数据库已存在
-- ============================================================================

USE center;

-- ----------------------------------------------------------------------------
-- 1. role 角色表（1-管理员 2-健康管家）
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `role` (
  `id`          INT         NOT NULL AUTO_INCREMENT COMMENT '主键',
  `create_time` DATETIME(6) NOT NULL                COMMENT '创建时间',
  `update_time` DATETIME(6)     NULL                COMMENT '更新时间',
  `update_by`   INT             NULL                COMMENT '更新人',
  `is_deleted`  INT         NOT NULL DEFAULT 0      COMMENT '逻辑删除标记（0：显示；1：隐藏）',
  `name`        VARCHAR(50) NOT NULL                COMMENT '系统角色名',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色表';

-- ----------------------------------------------------------------------------
-- 2. user 用户表
--    注意：文档中 password 长度为 20，此处放宽到 64 以容纳摘要值
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `user` (
  `id`           INT          NOT NULL AUTO_INCREMENT COMMENT '主键',
  `create_time`  DATETIME(6)  NOT NULL                COMMENT '创建时间',
  `create_by`    INT          NOT NULL                COMMENT '创建者',
  `update_time`  DATETIME(6)      NULL                COMMENT '更新时间',
  `update_by`    INT              NULL                COMMENT '更新者',
  `is_deleted`   INT          NOT NULL DEFAULT 0      COMMENT '逻辑删除标记（0：显示；1：隐藏）',
  `nickname`     VARCHAR(20)  NOT NULL                COMMENT '真实姓名',
  `username`     VARCHAR(20)  NOT NULL                COMMENT '系统账号',
  `password`     VARCHAR(64)  NOT NULL                COMMENT '密码',
  `sex`          INT          NOT NULL DEFAULT 0      COMMENT '性别（0：女 1：男）',
  `email`        VARCHAR(254)     NULL                COMMENT '邮箱',
  `phone_number` VARCHAR(20)  NOT NULL                COMMENT '电话号码',
  `role_id`      INT          NOT NULL                COMMENT '系统角色编号（1-管理员 2-健康管家）',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- ----------------------------------------------------------------------------
-- 3. menu 菜单表
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `menu` (
  `id`          INT          NOT NULL AUTO_INCREMENT COMMENT '主键',
  `menus_index` VARCHAR(5)       NULL                COMMENT '一级菜单索引',
  `title`       VARCHAR(50)  NOT NULL                COMMENT '菜单标题',
  `icon`        VARCHAR(50)  NOT NULL                COMMENT '菜单图标',
  `path`        VARCHAR(100)     NULL                COMMENT '菜单路径',
  `parent_id`   INT              NULL                COMMENT '父级Id',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='菜单表';

-- ----------------------------------------------------------------------------
-- 4. rolemenu 角色菜单对应表
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `rolemenu` (
  `id`      INT NOT NULL AUTO_INCREMENT COMMENT '主键',
  `role_id` INT NOT NULL                COMMENT '角色编号',
  `menu`    INT NOT NULL                COMMENT '菜单编号',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_role_menu` (`role_id`, `menu`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色菜单对应表';

-- ============================================================================
-- 初始数据
-- ============================================================================

-- 角色：1-系统管理员  2-健康管家(护工)
INSERT IGNORE INTO `role` (`id`, `create_time`, `is_deleted`, `name`) VALUES
  (1, NOW(6), 0, '系统管理员'),
  (2, NOW(6), 0, '健康管家');

-- 初始 3 个管理员 admin / admin1 / admin2，密码与账号相同
INSERT IGNORE INTO `user`
  (`id`, `create_time`, `create_by`, `is_deleted`, `nickname`, `username`, `password`, `sex`, `email`, `phone_number`, `role_id`)
VALUES
  (1, NOW(6), 1, 0, '超级管理员', 'admin',  'admin',  1, NULL, '13800000001', 1),
  (2, NOW(6), 1, 0, '管理员一',   'admin1', 'admin1', 1, NULL, '13800000002', 1),
  (3, NOW(6), 1, 0, '管理员二',   'admin2', 'admin2', 1, NULL, '13800000003', 1);

-- 菜单（parent_id = NULL 为一级菜单）
-- 【编号约定】menus_index 即控制台功能编号，格式统一为「一级菜单序号 + 两位流水号」：
--   客户管理 1x、床位管理 2x、护理管理 3x、健康管家 4x、基础数据维护 5x、申请办理 6x。
--   全部是「一级菜单 + 叶子功能」两级结构，**不存在可点却无功能的容器菜单**。
-- 【为什么用 ON DUPLICATE KEY UPDATE 而不是 INSERT IGNORE】
--   INSERT IGNORE 对已存在的 id 会直接跳过，导致脚本改动后无法生效（曾踩坑：
--   menus_index 一直停留在 NULL）。这里改为命中主键即更新，保证脚本可重复执行且生效。
INSERT INTO `menu` (`id`, `menus_index`, `title`, `icon`, `path`, `parent_id`) VALUES
  (1, NULL, '客户管理',   'User',        '/customer',   NULL),
  (2, NULL, '床位管理',   'Grid',        '/bed',        NULL),
  (3, NULL, '护理管理',   'FirstAidKit', '/nurse',      NULL),
  (4, NULL, '健康管家',   'Avatar',      '/steward',    NULL),
  (5, NULL, '基础数据维护','Setting',    '/system',     NULL),
  (6, NULL, '申请办理',   'Promotion',  '/apply',      NULL),
  -- 客户管理子菜单（管理员侧）
  (10, '10', '客户信息列表', 'Search',  '/customer/list',     1),
  (11, '11', '入住登记', 'EditPen',   '/customer/checkin',  1),
  (12, '12', '退住登记', 'Document',  '/customer/backdown', 1),
  (13, '13', '外出登记', 'Van',       '/customer/outward',  1),
  (14, '14', '删除客户', 'Delete',    '/customer/delete',   1),
  (15, '15', '修改客户', 'Edit',      '/customer/update',   1),
  -- 床位管理子菜单
  (21, '21', '床位示意图', 'Picture',  '/bed/sketch',   2),
  (22, '22', '床位管理',   'Operation','/bed/manage',   2),
  -- 护理管理子菜单
  (31, '31', '护理级别',     'Medal',   '/nurse/level',   3),
  (32, '32', '护理项目',     'List',    '/nurse/content', 3),
  (33, '33', '客户护理设置', 'Tools',   '/nurse/setting', 3),
  (34, '34', '护理记录',     'Notebook','/nurse/record',  3),
  -- 健康管家子菜单
  (41, '41', '设置服务对象', 'Connection', '/steward/target', 4),
  (42, '42', '服务关注',     'Star',       '/steward/follow', 4),
  (43, '43', '日常护理',     'FirstAidKit','/steward/daily',  4),
  (44, '44', '护理记录',     'Notebook',   '/steward/record', 4),
  -- 基础数据维护子菜单
  (51, '51', '用户管理', 'UserFilled', '/system/user', 5),
  -- 申请办理子菜单（健康管家侧，6 开头，与其他菜单编号风格一致）
  (61, '61', '提交退住申请',    'EditPen', '/apply/backdown/submit', 6),
  (62, '62', '我的客户退住申请', 'List',    '/apply/backdown/list',   6),
  (63, '63', '提交外出申请',    'EditPen', '/apply/outward/submit',  6),
  (64, '64', '我的客户外出申请', 'List',    '/apply/outward/list',    6),
  (65, '65', '登记回院时间',    'Timer',   '/apply/outward/return',  6)
ON DUPLICATE KEY UPDATE
  `menus_index` = VALUES(`menus_index`),
  `title`       = VALUES(`title`),
  `icon`        = VALUES(`icon`),
  `path`        = VALUES(`path`),
  `parent_id`   = VALUES(`parent_id`);

-- 清理历史上存在、现已废弃的菜单项
--   18 回院登记（已并入申请办理）；16/17/1601/1602/1701/1702/1703 旧的三级申请菜单
DELETE FROM `rolemenu` WHERE `menu` IN (18, 16, 17, 1601, 1602, 1701, 1702, 1703);
DELETE FROM `menu` WHERE `id` IN (18, 16, 17, 1601, 1602, 1701, 1702, 1703);

-- 角色菜单：按角色分别授予权限（不再让管理员「拥有全部菜单」，
-- 避免管理员看到护工专属的申请办理、日常护理等无关菜单）
-- 【为什么先按角色清空再插入】保证本段是权限的唯一权威来源，可安全重复执行。
DELETE FROM `rolemenu` WHERE `role_id` IN (1, 2);

-- 管理员：客户管理(1)、床位管理(2)、护理管理(3)、健康管家(4)、基础数据维护(5)
INSERT INTO `rolemenu` (`role_id`, `menu`) VALUES
  (1, 1), (1, 10), (1, 11), (1, 12), (1, 13), (1, 14), (1, 15),
  (1, 2), (1, 21), (1, 22),
  (1, 3), (1, 31), (1, 32), (1, 33), (1, 34),
  (1, 4), (1, 41), (1, 42),
  (1, 5), (1, 51);

-- 健康管家：健康管家(4) 的日常护理/护理记录 + 申请办理(6)
INSERT INTO `rolemenu` (`role_id`, `menu`) VALUES
  (2, 4), (2, 43), (2, 44),
  (2, 6), (2, 61), (2, 62), (2, 63), (2, 64), (2, 65);

-- ============================================================================
-- 校验
-- ============================================================================
SELECT '--- role ---' AS `section`; SELECT * FROM `role`;
SELECT '--- user ---' AS `section`; SELECT id, nickname, username, role_id, is_deleted FROM `user`;
SELECT '--- rolemenu count ---' AS `section`; SELECT role_id, COUNT(*) AS menu_count FROM `rolemenu` GROUP BY role_id;
