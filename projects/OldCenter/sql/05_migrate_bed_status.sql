-- ============================================================================
-- 东软颐养中心  05_migrate_bed_status.sql
-- 用途：把 bed.bed_status 统一为《数据库设计》口径
--         1 = 空闲   2 = 有人   3 = 外出
--
-- 背景：当前数据库同一列混用了两套编码（旧口径 0=空闲 1=有人 2=外出），
--       与文档规定的 1=空闲 2=有人 3=外出 冲突。本脚本按旧口径整体映射。
--
-- 【设计要点 · 踩坑记录】
--   绝对不要写成三条顺序 UPDATE（WHERE =0 / =1 / =2）！
--   MySQL 的 UPDATE 会看到前一条语句已写入的新值，三行互不相关的记录会被
--   逐条串味：实测影响行数为 3 → 4 → 6，最终 6 行全部变成 3（外出）。
--   正确做法是「单条 UPDATE + CASE」原子映射，每条记录只被求值一次。
--
-- 执行前请确认已备份：center-backup\center-full-*.sql
-- 回滚脚本：05_migrate_bed_status_rollback.sql
-- ============================================================================

USE center;

-- ---------------------------------------------------------------------------
-- 事前校验：确认当前数据是「旧口径」，避免重复执行造成二次平移
-- ---------------------------------------------------------------------------
SELECT '=== 迁移前 bed_status 分布（应为 0/1/2）===' AS `step`;
SELECT bed_status,
       CASE bed_status WHEN 0 THEN '空闲(旧)' WHEN 1 THEN '有人(旧)' WHEN 2 THEN '外出(旧)'
                       ELSE '★非法值' END AS meaning,
       COUNT(*) AS cnt
FROM bed GROUP BY bed_status ORDER BY bed_status;

-- 若已存在新口径值（1 与 2 无法区分新旧），此处给出数量供人工判断
SELECT '=== 非法值检查（应为空）===' AS `step`;
SELECT id, room_no, bed_no, bed_status FROM bed WHERE bed_status NOT IN (0, 1, 2);

-- ---------------------------------------------------------------------------
-- 原子映射：0→1  1→2  2→3
-- ---------------------------------------------------------------------------
START TRANSACTION;

UPDATE `bed`
SET `bed_status` = CASE `bed_status`
                     WHEN 0 THEN 1
                     WHEN 1 THEN 2
                     WHEN 2 THEN 3
                     ELSE `bed_status`
                   END;

-- 断言：不应再有 0/1/2 残留（新口径下 1/2/3 均为合法值，
--       故此处只校验「0 已消失」，0 在任何口径下都不该出现）
SELECT '=== 事务内校验：残留 0 的行数（应为 0）===' AS `step`;
SELECT COUNT(*) AS rows_with_status_0 FROM bed WHERE bed_status = 0;

COMMIT;

-- ---------------------------------------------------------------------------
-- 事后校验：期望 3 空闲 / 2 有人 / 1 外出（共 6 床）
-- ---------------------------------------------------------------------------
SELECT '=== 迁移后 bed_status 分布 ===' AS `step`;
SELECT bed_status,
       CASE bed_status WHEN 1 THEN '空闲' WHEN 2 THEN '有人' WHEN 3 THEN '外出'
                       ELSE '★异常值' END AS meaning,
       COUNT(*) AS cnt
FROM bed GROUP BY bed_status ORDER BY bed_status;

SELECT '=== 明细 ===' AS `step`;
SELECT id, room_no, bed_no, bed_status,
       CASE bed_status WHEN 1 THEN '空闲' WHEN 2 THEN '有人' WHEN 3 THEN '外出'
                       ELSE '★异常值' END AS meaning
FROM bed ORDER BY room_no, bed_no;

SELECT '=== 异常值检查（应为空）===' AS `step`;
SELECT id, room_no, bed_no, bed_status FROM bed WHERE bed_status NOT IN (1, 2, 3);
