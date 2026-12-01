-- ============================================================================
-- 东软颐养中心  11_fix_building_606.sql
-- 用途：修正「606 被误当成房间」的数据问题。
--
-- 【背景】
--   需求规定：楼栋信息不维护，固定 606；「房间号」是另一回事（按楼层编号 101、201…）。
--   但原数据里：
--     · room 表有一条 ('6', 606)，把 606 当成了房间
--     · bed 表有 room_no=606 的床位（id=101 的 '101'、id=133 的 '6060'）
--     · 客户 李四 的 room_no='606'、building_no='6'（building_no 本应固定 606）
--   本脚本把这些脏数据改回正确口径。
--
-- 执行前请确认已备份：center-backup\center-full-*.sql
-- ============================================================================

USE center;

SELECT '=== 修复前 ===' AS `step`;
SELECT '--- room 里的 606 ---' AS t;
SELECT id, room_floor, room_no FROM room WHERE room_no = 606;
SELECT '--- bed 里的 606 ---' AS t;
SELECT id, room_no, bed_no, bed_status FROM bed WHERE room_no = 606;
SELECT '--- 客户李四 ---' AS t;
SELECT id, customer_name, room_no, building_no, bed_id FROM customer WHERE id = 2;

START TRANSACTION;

-- 1. 删除错误的「606 房间」（606 是楼栋，不是房间）
DELETE FROM `room` WHERE `room_no` = 606;

-- 2. 把原「606 房间」的床位 101 迁到真实房间 101（床号 10105，避开 10101~10104）
UPDATE `bed` SET `room_no` = 101, `bed_no` = '10105' WHERE `id` = 101 AND `room_no` = 606;

-- 3. 删除演示数据里「606 房间」的床位 6060（该房间本就不该存在）
DELETE FROM `bed` WHERE `id` = 133 AND `room_no` = 606 AND `bed_no` = '6060';

-- 4. 修正客户李四：房间改为 101，楼栋固定 606
UPDATE `customer` SET `room_no` = '101', `building_no` = '606' WHERE `id` = 2;

COMMIT;

SELECT '=== 修复后 ===' AS `step`;
SELECT '--- room 表（不应再有 606）---' AS t;
SELECT id, room_floor, room_no FROM room ORDER BY room_floor, room_no;
SELECT '--- bed 表 room_no=606（应为空）---' AS t;
SELECT id, room_no, bed_no, bed_status FROM bed WHERE room_no = 606;
SELECT '--- 客户表 ---' AS t;
SELECT id, customer_name, room_no, building_no, bed_id, is_deleted FROM customer ORDER BY id;

SELECT '=== 校验：building_no 非 606 的客户（应为空）===' AS `step`;
SELECT id, customer_name, building_no FROM customer WHERE building_no <> '606' AND building_no IS NOT NULL;
