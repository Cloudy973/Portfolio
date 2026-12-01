-- ============================================================================
-- 东软颐养中心  08_room_and_demo_beds.sql
-- 用途：
--   1) 建立《数据库设计》1.3.3.4 的 room 房间表
--   2) 为「床位示意图 / 按楼层查房间及床位」功能补充演示数据
--      （原库仅 101、102、606 三个房间共 6 张床，不足以演示楼层分组）
--
-- 幂等：可重复执行
-- 回滚：见文件末尾 08_room_and_demo_beds_rollback.sql
--
-- 【说明】本脚本新增的是演示数据，不修改任何既有床位记录。
--   已存在的 bed.id = 1~5、101 保持原样。
-- ============================================================================

USE center;

-- ----------------------------------------------------------------------------
-- 1. room 房间表（文档 1.3.3.4）
--    room_floor 文档定义为 varchar(10)
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `room` (
  `id`         INT         NOT NULL AUTO_INCREMENT COMMENT '主键',
  `room_floor` VARCHAR(10) NOT NULL                COMMENT '房间楼层',
  `room_no`    INT         NOT NULL                COMMENT '房间编号',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_room_floor_no` (`room_floor`, `room_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='房间表';

-- ----------------------------------------------------------------------------
-- 2. 房间数据
--    已存在床位的房间：101、102；再补若干房间使每层都有内容。
--    【重要】606 是「楼栋号」不是房间号，绝不能作为 room_no 出现在这里。
-- ----------------------------------------------------------------------------
INSERT IGNORE INTO `room` (`room_floor`, `room_no`) VALUES
  ('1', 101), ('1', 102), ('1', 103), ('1', 104),
  ('2', 201), ('2', 202), ('2', 203),
  ('3', 301), ('3', 302);

-- ----------------------------------------------------------------------------
-- 3. 演示床位
--    规则：每房间 4 张床，bed_no = 房间号 + 两位序号
--    bed_status 采用文档口径：1=空闲 2=有人 3=外出
--    为避免与既有 bed_no 冲突，使用 NOT EXISTS 判断
-- ----------------------------------------------------------------------------
INSERT INTO `bed` (`room_no`, `bed_status`, `remarks`, `bed_no`)
SELECT r.room_no,
       1,
       '演示数据',
       CONCAT(r.room_no, LPAD(n.seq, 2, '0'))
FROM `room` r
JOIN (SELECT 1 AS seq UNION ALL SELECT 2 UNION ALL SELECT 3 UNION ALL SELECT 4) n
WHERE r.room_no NOT IN (101, 102)
  AND NOT EXISTS (
      SELECT 1 FROM `bed` b
      WHERE b.room_no = r.room_no
        AND b.bed_no = CONCAT(r.room_no, LPAD(n.seq, 2, '0'))
  );

-- ----------------------------------------------------------------------------
-- 4. 校验
-- ----------------------------------------------------------------------------
SELECT '=== room 表内容（按楼层）===' AS `step`;
SELECT id, room_floor, room_no FROM room ORDER BY room_floor, room_no;

SELECT '=== 各楼层房间数 ===' AS `step`;
SELECT room_floor, COUNT(*) AS room_count FROM room GROUP BY room_floor ORDER BY room_floor;

SELECT '=== 各房间床位数与空闲数 ===' AS `step`;
SELECT b.room_no,
       COUNT(*) AS bed_total,
       SUM(CASE WHEN b.bed_status = 1 THEN 1 ELSE 0 END) AS free_cnt,
       SUM(CASE WHEN b.bed_status = 2 THEN 1 ELSE 0 END) AS occupied_cnt,
       SUM(CASE WHEN b.bed_status = 3 THEN 1 ELSE 0 END) AS out_cnt
FROM bed b
GROUP BY b.room_no
ORDER BY b.room_no;

SELECT '=== 全局床位统计（床位示意图数据源）===' AS `step`;
SELECT COUNT(*) AS total,
       SUM(CASE WHEN bed_status = 1 THEN 1 ELSE 0 END) AS free_cnt,
       SUM(CASE WHEN bed_status = 2 THEN 1 ELSE 0 END) AS occupied_cnt,
       SUM(CASE WHEN bed_status = 3 THEN 1 ELSE 0 END) AS out_cnt
FROM bed;
