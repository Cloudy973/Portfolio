-- ============================================================================
-- 东软颐养中心  10_seed_nursing_demo.sql
-- 用途：为护理模块与健康管家模块补充可演示的基础数据，并修正一处孤儿关联。
--
-- 【执行前的数据现状（已核对）】
--   nursecontent     : 2 条，但 status 均为 2（停用），无法用于购买/配置演示
--   nurselevel       : 1 条（高级护理，启用）
--   nurselevelitem   : 1 条 —— level_id=1 关联 item_id=102，但 102 号项目并不存在（孤儿关联）
--   customernurseitem: 0 条
--   user             : 只有 3 个管理员，role_id=2（健康管家）无在岗账号
--
-- 【本脚本做什么】
--   1) 新增 6 个「启用」状态的护理项目（保留你原有的 2 条停用记录不动，便于验证停用逻辑）
--   2) 新增 2 位健康管家账号（密码 = 手机号后 6 位，符合需求附录）
--   3) 清理 nurselevelitem 中指向不存在项目的孤儿关联
--   4) 把 6 个新项目配置到「高级护理」级别下
--
-- 幂等：可重复执行
-- 回滚：见文件末尾 10_seed_nursing_demo_rollback.sql
-- ============================================================================

USE center;

-- ----------------------------------------------------------------------------
-- 1. 清理孤儿关联（level_id=1 指向不存在的项目 102）
-- ----------------------------------------------------------------------------
SELECT '=== 清理前：指向不存在项目的级别关联 ===' AS `step`;
SELECT nli.id, nli.level_id, nli.item_id
FROM nurselevelitem nli
LEFT JOIN nursecontent nc ON nli.item_id = nc.id
WHERE nc.id IS NULL;

DELETE nli FROM nurselevelitem nli
LEFT JOIN nursecontent nc ON nli.item_id = nc.id
WHERE nc.id IS NULL;

-- ----------------------------------------------------------------------------
-- 2. 新增启用状态的护理项目
--    编号 NC-001 ~ NC-006，按需求包含：编号/名称/价格/状态/执行周期/执行次数/描述
-- ----------------------------------------------------------------------------
INSERT INTO nursecontent
  (serial_number, nursing_name, service_price, message, status, execution_cycle, execution_times, is_deleted)
SELECT * FROM (
  SELECT 'NC-001' AS a, '生活协助照料'   AS b, '80.00'  AS c, '协助洗漱、穿衣、进食等日常生活照料'   AS d, 1 AS e, '每天'   AS f, '2次' AS g, 0 AS h
  UNION ALL SELECT 'NC-002', '生命体征监测', '50.00',  '每日测量并记录体温、血压、心率',         1, '每天',   '1次', 0
  UNION ALL SELECT 'NC-003', '协助服药',     '40.00',  '按医嘱提醒并协助老人按时服药',           1, '每天',   '3次', 0
  UNION ALL SELECT 'NC-004', '康复训练指导', '150.00', '由护理人员指导进行肢体康复训练',         1, '每周',   '3次', 0
  UNION ALL SELECT 'NC-005', '助浴服务',     '100.00', '协助老人洗浴，注意防滑与保暖',           1, '每周',   '2次', 0
  UNION ALL SELECT 'NC-006', '心理关怀陪伴', '60.00',  '陪聊、疏导情绪、组织文娱活动',           1, '每周',   '5次', 0
) t
WHERE NOT EXISTS (SELECT 1 FROM nursecontent nc WHERE nc.serial_number = t.a);

-- ----------------------------------------------------------------------------
-- 3. 新增健康管家账号
--    密码 = 手机号后 6 位（需求规格说明书 5.1 附录）
--    性别沿用 user 表口径：0 女 / 1 男
-- ----------------------------------------------------------------------------
INSERT INTO `user`
  (create_time, create_by, is_deleted, nickname, username, password, sex, email, phone_number, role_id)
SELECT NOW(6), 1, 0, t.nick, t.uname, RIGHT(t.phone, 6), t.sex, NULL, t.phone, 2
FROM (
  SELECT '王护工' AS nick, 'nurse001' AS uname, 0 AS sex, '13811115678' AS phone
  UNION ALL SELECT '赵护工', 'nurse002', 1, '13822265432'
) t
WHERE NOT EXISTS (SELECT 1 FROM `user` u WHERE u.username = t.uname);

-- 幂等校正：确保在岗护工的密码严格等于手机号后 6 位
UPDATE `user`
SET password = RIGHT(phone_number, 6)
WHERE role_id = 2
  AND is_deleted = 0
  AND phone_number IS NOT NULL
  AND CHAR_LENGTH(phone_number) >= 6
  AND password <> RIGHT(phone_number, 6);

-- ----------------------------------------------------------------------------
-- 4. 把全部启用项目配置到「高级护理」级别下
-- ----------------------------------------------------------------------------
INSERT INTO nurselevelitem (level_id, item_id)
SELECT 1, nc.id FROM nursecontent nc
WHERE nc.status = 1
  AND (nc.is_deleted = 0 OR nc.is_deleted IS NULL)
  AND NOT EXISTS (
      SELECT 1 FROM nurselevelitem nli WHERE nli.level_id = 1 AND nli.item_id = nc.id
  );

-- ----------------------------------------------------------------------------
-- 校验
-- ----------------------------------------------------------------------------
SELECT '=== 护理项目（启用/停用）===' AS `step`;
SELECT id, serial_number, nursing_name, service_price, status,
       CASE status WHEN 1 THEN '启用' WHEN 2 THEN '停用' ELSE '未知' END AS status_text,
       execution_cycle, execution_times, is_deleted
FROM nursecontent ORDER BY status, id;

SELECT '=== 护理级别 ===' AS `step`;
SELECT id, level_name, level_status FROM nurselevel;

SELECT '=== 级别-项目配置（高级护理）===' AS `step`;
SELECT nli.id, nli.level_id, nl.level_name, nli.item_id, nc.nursing_name, nc.status
FROM nurselevelitem nli
LEFT JOIN nurselevel nl ON nli.level_id = nl.id
LEFT JOIN nursecontent nc ON nli.item_id = nc.id
ORDER BY nli.item_id;

SELECT '=== 健康管家账号 ===' AS `step`;
SELECT id, nickname, username, password, sex, phone_number, role_id, is_deleted
FROM user WHERE role_id = 2 ORDER BY id;

SELECT '=== 孤儿关联检查（应为空）===' AS `step`;
SELECT nli.id, nli.level_id, nli.item_id
FROM nurselevelitem nli
LEFT JOIN nursecontent nc ON nli.item_id = nc.id
WHERE nc.id IS NULL;
