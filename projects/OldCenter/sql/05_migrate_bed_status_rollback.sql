-- ============================================================================
-- 东软颐养中心  05_migrate_bed_status_rollback.sql
-- 用途：回滚 05_migrate_bed_status.sql，把 bed.bed_status 还原为旧口径
--         0 = 空闲   1 = 有人   2 = 外出
--
-- 【设计要点】与迁移脚本同理，必须使用「单条 UPDATE + CASE」原子映射，
--   写成三条顺序 UPDATE 会因 MySQL 可见已写入的新值而串味。
-- ============================================================================

USE center;

SELECT '=== 回滚前 bed_status 分布 ===' AS `step`;
SELECT bed_status, COUNT(*) AS cnt FROM bed GROUP BY bed_status ORDER BY bed_status;

START TRANSACTION;

-- 原子映射：3→2  2→1  1→0
UPDATE `bed`
SET `bed_status` = CASE `bed_status`
                     WHEN 3 THEN 2
                     WHEN 2 THEN 1
                     WHEN 1 THEN 0
                     ELSE `bed_status`
                   END;

COMMIT;

SELECT '=== 回滚后 bed_status 分布（应为 0/1/2）===' AS `step`;
SELECT bed_status,
       CASE bed_status WHEN 0 THEN '空闲(旧)' WHEN 1 THEN '有人(旧)' WHEN 2 THEN '外出(旧)'
                       ELSE '★异常值' END AS meaning,
       COUNT(*) AS cnt
FROM bed GROUP BY bed_status ORDER BY bed_status;

SELECT '=== 明细 ===' AS `step`;
SELECT id, room_no, bed_no, bed_status FROM bed ORDER BY room_no, bed_no;
