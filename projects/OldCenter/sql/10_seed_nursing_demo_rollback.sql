-- ============================================================================
-- 东软颐养中心  10_seed_nursing_demo_rollback.sql
-- 用途：回滚 10_seed_nursing_demo.sql
--
-- ⚠️ 注意：孤儿关联的清理无法回滚（原关联本就指向不存在的项目，属无效数据）。
--    本脚本只清理「本脚本新增」的内容：
--      · 编号 NC-001 ~ NC-006 的护理项目及其级别关联
--      · 账号 nurse001 / nurse002
-- ============================================================================

USE center;

SELECT '=== 回滚前：即将删除的护理项目 ===' AS `step`;
SELECT id, serial_number, nursing_name FROM nursecontent
WHERE serial_number IN ('NC-001','NC-002','NC-003','NC-004','NC-005','NC-006');

START TRANSACTION;

-- 1. 先删级别关联，避免留下孤儿
DELETE nli FROM nurselevelitem nli
JOIN nursecontent nc ON nli.item_id = nc.id
WHERE nc.serial_number IN ('NC-001','NC-002','NC-003','NC-004','NC-005','NC-006');

-- 2. 若这些项目已被客户购买，则改为逻辑隐藏而不是物理删除，保护业务数据
UPDATE nursecontent SET is_deleted = 1
WHERE serial_number IN ('NC-001','NC-002','NC-003','NC-004','NC-005','NC-006')
  AND id IN (SELECT DISTINCT item_id FROM customernurseitem);

-- 3. 未被购买的直接物理删除
DELETE FROM nursecontent
WHERE serial_number IN ('NC-001','NC-002','NC-003','NC-004','NC-005','NC-006')
  AND id NOT IN (SELECT DISTINCT item_id FROM customernurseitem);

-- 4. 删除本脚本新增的健康管家账号（若已被指派服务对象则逻辑隐藏）
UPDATE user SET is_deleted = 1
WHERE username IN ('nurse001','nurse002')
  AND id IN (SELECT DISTINCT user_id FROM customer WHERE user_id IS NOT NULL AND user_id > 0);

DELETE FROM user
WHERE username IN ('nurse001','nurse002')
  AND id NOT IN (SELECT DISTINCT user_id FROM customer WHERE user_id IS NOT NULL AND user_id > 0);

COMMIT;

SELECT '=== 回滚后：护理项目 ===' AS `step`;
SELECT id, serial_number, nursing_name, status, is_deleted FROM nursecontent ORDER BY id;

SELECT '=== 回滚后：健康管家账号 ===' AS `step`;
SELECT id, nickname, username, is_deleted FROM user WHERE role_id = 2 ORDER BY id;
