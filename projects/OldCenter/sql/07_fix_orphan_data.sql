-- ============================================================================
-- 东软颐养中心  07_fix_orphan_data.sql
-- 用途：修复 06_data_audit.sql 体检出的脏数据，使外键指向自洽。
-- 前提：已执行 05_migrate_bed_status.sql（床位状态为新口径 1/2/3）
-- 执行前请确认已备份：center-backup\center-full-*.sql
--
-- 【本次修复前的原始值（用于人工回滚）】
--   customer.id=2          : room_no='606', bed_id=103, filepath=''
--   beddetails.id=4        : bed_id=103, customer_id=2, is_deleted=0
--   beddetails.id=1        : customer_id=202610101（该客户不存在）, bed_id=1, is_deleted=0
--   customer.filepath      : 原为 NOT NULL 且无默认值
-- ============================================================================

USE center;

-- ---------------------------------------------------------------------------
-- 修复前留档
-- ---------------------------------------------------------------------------
SELECT '=== 修复前：customer ===' AS `step`;
SELECT id, customer_name, room_no, bed_id, is_deleted, filepath FROM customer ORDER BY id;

SELECT '=== 修复前：beddetails ===' AS `step`;
SELECT * FROM beddetails ORDER BY id;

START TRANSACTION;

-- ---------------------------------------------------------------------------
-- 修复 1：customer.id=2 的 bed_id=103 指向不存在的床位
--   606 房间唯一的床位是 bed.id=101（bed_no='101'），故把客户指到该床位。
-- ---------------------------------------------------------------------------
UPDATE `customer` SET `bed_id` = 101 WHERE `id` = 2 AND `bed_id` = 103;

-- ---------------------------------------------------------------------------
-- 修复 2：beddetails.id=4 同步指向 bed.id=101
-- ---------------------------------------------------------------------------
UPDATE `beddetails` SET `bed_id` = 101 WHERE `id` = 4 AND `bed_id` = 103;

-- ---------------------------------------------------------------------------
-- 修复 3：beddetails.id=1 是孤儿记录（customer_id=202610101 无对应客户），
--   且 bed_id=1 与 customer_id 不匹配，属于手工误录。
--   处理方式：逻辑隐藏（保留痕迹，便于追溯），不物理删除。
--   如希望彻底清理，请执行文件末尾注释中的 DELETE 语句。
-- ---------------------------------------------------------------------------
UPDATE `beddetails` SET `is_deleted` = 1 WHERE `id` = 1 AND `customer_id` = 202610101;

COMMIT;

-- ---------------------------------------------------------------------------
-- 修复 4：filepath 是 NOT NULL 字段且无默认值，原先只能靠代码硬塞空字符串，
--   极易触发 "Column 'filepath' cannot be null" / "Field doesn't have a default value"。
--   DDL 语句自带隐式提交，故必须放在事务之外。
-- ---------------------------------------------------------------------------
ALTER TABLE `customer`
  MODIFY COLUMN `filepath` VARCHAR(50) NOT NULL DEFAULT '' COMMENT '头像路径';

-- ---------------------------------------------------------------------------
-- 修复后校验：以下三个查询都应为空
-- ---------------------------------------------------------------------------
SELECT '=== 校验1：customer.bed_id 失配（应为空）===' AS `step`;
SELECT c.id, c.customer_name, c.bed_id
FROM customer c LEFT JOIN bed b ON c.bed_id = b.id
WHERE c.bed_id > 0 AND b.id IS NULL;

SELECT '=== 校验2：beddetails.bed_id 失配（应为空）===' AS `step`;
SELECT bd.id, bd.bed_id FROM beddetails bd LEFT JOIN bed b ON bd.bed_id = b.id
WHERE b.id IS NULL;

SELECT '=== 校验3：beddetails 孤儿客户（应为空）===' AS `step`;
SELECT bd.id, bd.customer_id FROM beddetails bd LEFT JOIN customer c ON bd.customer_id = c.id
WHERE c.id IS NULL;

SELECT '=== 修复后：customer ===' AS `step`;
SELECT id, customer_name, room_no, bed_id, is_deleted FROM customer ORDER BY id;

SELECT '=== 修复后：beddetails ===' AS `step`;
SELECT * FROM beddetails ORDER BY id;

SELECT '=== 修复后：customer.filepath 列定义 ===' AS `step`;
SELECT column_name, column_type, is_nullable, column_default
FROM information_schema.columns
WHERE table_schema = 'center' AND table_name = 'customer' AND column_name = 'filepath';

-- ============================================================================
-- 【彻底清理孤儿记录的备选语句（默认不执行）】
-- DELETE FROM beddetails WHERE id = 1 AND customer_id = 202610101;
-- ============================================================================
