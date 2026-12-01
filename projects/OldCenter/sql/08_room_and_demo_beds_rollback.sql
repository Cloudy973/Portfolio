-- ============================================================================
-- 东软颐养中心  08_room_and_demo_beds_rollback.sql
-- 用途：回滚 08_room_and_demo_beds.sql
--   —— 仅删除本次新增的「演示数据」床位与 room 表内容，
--      不影响原有 bed.id = 1~5、101 及任何客户数据。
-- ============================================================================

USE center;

SELECT '=== 回滚前：即将删除的演示床位 ===' AS `step`;
SELECT id, room_no, bed_no, bed_status, remarks FROM bed WHERE remarks = '演示数据' ORDER BY room_no, bed_no;

START TRANSACTION;

-- 仅删除本脚本插入的演示床位；若这些床位已被客户占用则跳过，避免破坏业务数据
DELETE FROM `bed`
WHERE `remarks` = '演示数据'
  AND `id` NOT IN (SELECT DISTINCT `bed_id` FROM `customer` WHERE `bed_id` > 0 AND `is_deleted` = 0);

COMMIT;

SELECT '=== 回滚后：床位数 ===' AS `step`;
SELECT room_no, COUNT(*) AS bed_total FROM bed GROUP BY room_no ORDER BY room_no;

-- room 表如需一并删除，请手工执行下面这句（默认不执行）：
-- DROP TABLE IF EXISTS `room`;
