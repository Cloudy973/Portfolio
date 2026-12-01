-- ============================================================================
-- 东软颐养中心  09_nurserecord.sql
-- 用途：建立《数据库设计》1.3.3.11 的 nurserecord 护理记录表
--
-- 【说明】该表在数据库设计文档中已定义，但原 center 库中缺失，
--   导致「护理记录」「日常护理」功能无表可写，本脚本补齐。
-- 幂等：可重复执行
-- ============================================================================

USE center;

CREATE TABLE IF NOT EXISTS `nurserecord` (
  `id`              INT          NOT NULL AUTO_INCREMENT COMMENT '主键',
  `is_deleted`      INT          NOT NULL DEFAULT 0      COMMENT '逻辑删除标记（0：显示；1：隐藏）',
  `customer_id`     INT          NOT NULL                COMMENT '客户ID',
  `item_id`         INT          NOT NULL                COMMENT '护理项目ID',
  `nursing_time`    DATETIME     NOT NULL                COMMENT '护理时间',
  `nursing_content` VARCHAR(255)     NULL                COMMENT '护理内容',
  `nursing_count`   INT          NOT NULL DEFAULT 1      COMMENT '护理数量',
  `user_id`         INT          NOT NULL                COMMENT '护理人员ID',
  PRIMARY KEY (`id`),
  KEY `idx_nr_customer` (`customer_id`),
  KEY `idx_nr_item` (`item_id`),
  KEY `idx_nr_user` (`user_id`),
  KEY `idx_nr_time` (`nursing_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='护理记录表';

-- ----------------------------------------------------------------------------
-- 校验
-- ----------------------------------------------------------------------------
SELECT '=== nurserecord 表结构 ===' AS `step`;
SELECT column_name, column_type, is_nullable, column_default, column_comment
FROM information_schema.columns
WHERE table_schema = 'center' AND table_name = 'nurserecord'
ORDER BY ordinal_position;

SELECT '=== center 库全部表（应为 14 张）===' AS `step`;
SELECT table_name FROM information_schema.tables
WHERE table_schema = 'center' ORDER BY table_name;
