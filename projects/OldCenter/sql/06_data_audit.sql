-- ============================================================================
-- 东软颐养中心  06_data_audit.sql
-- 用途：体检数据库现存脏数据。纯查询，不做任何修改。
-- ============================================================================

USE center;

SELECT '=== 1. bed 表床位状态分布（迁移后应为 1/2/3）===' AS `section`;
SELECT bed_status,
       CASE bed_status WHEN 1 THEN '空闲' WHEN 2 THEN '有人' WHEN 3 THEN '外出'
                       ELSE '★不合法' END AS meaning,
       COUNT(*) AS cnt
FROM bed GROUP BY bed_status ORDER BY bed_status;

SELECT '=== 2. customer.bed_id 指向不存在的床位（外键失配）===' AS `section`;
SELECT c.id AS customer_id, c.customer_name, c.bed_id, c.room_no, c.is_deleted
FROM customer c
LEFT JOIN bed b ON c.bed_id = b.id
WHERE c.bed_id IS NOT NULL AND c.bed_id > 0 AND b.id IS NULL;

SELECT '=== 3. beddetails.customer_id 指向不存在的客户（孤儿记录）===' AS `section`;
SELECT bd.id AS beddetails_id, bd.customer_id, bd.bed_id, bd.start_date, bd.end_date, bd.is_deleted
FROM beddetails bd
LEFT JOIN customer c ON bd.customer_id = c.id
WHERE c.id IS NULL;

SELECT '=== 4. beddetails.bed_id 指向不存在的床位 ===' AS `section`;
SELECT bd.id AS beddetails_id, bd.customer_id, bd.bed_id, bd.is_deleted
FROM beddetails bd
LEFT JOIN bed b ON bd.bed_id = b.id
WHERE b.id IS NULL;

SELECT '=== 5. 同一客户存在多条 is_deleted=0 的生效床位详情（应仅 1 条）===' AS `section`;
SELECT customer_id, COUNT(*) AS active_cnt
FROM beddetails
WHERE is_deleted = 0
GROUP BY customer_id
HAVING COUNT(*) > 1;

SELECT '=== 6. 床位状态 = 有人(2) 但客户表无对应占用者 ===' AS `section`;
SELECT b.id AS bed_id, b.room_no, b.bed_no, b.bed_status
FROM bed b
LEFT JOIN customer c ON c.bed_id = b.id AND c.is_deleted = 0
WHERE b.bed_status = 2 AND c.id IS NULL;

SELECT '=== 7. 客户占用了床位，但该床位状态不是 有人(2) ===' AS `section`;
SELECT c.id AS customer_id, c.customer_name, c.bed_id, b.bed_status,
       CASE b.bed_status WHEN 1 THEN '空闲' WHEN 3 THEN '外出' ELSE '★其它' END AS bed_meaning
FROM customer c
JOIN bed b ON c.bed_id = b.id
WHERE c.is_deleted = 0 AND b.bed_status <> 2;

SELECT '=== 8. customer.customer_sex 非 0/1 的异常值（文档：0=男 1=女）===' AS `section`;
SELECT id, customer_name, customer_sex FROM customer WHERE customer_sex NOT IN (0, 1);

SELECT '=== 9. customer 非空字段为空字符串的占位数据 ===' AS `section`;
SELECT id, customer_name,
       CASE WHEN idcard      = '' THEN 'idcard为空 '      ELSE '' END AS f1,
       CASE WHEN room_no     = '' THEN 'room_no为空 '     ELSE '' END AS f2,
       CASE WHEN building_no = '' THEN 'building_no为空 ' ELSE '' END AS f3,
       CASE WHEN contact_tel = '' THEN 'contact_tel为空 ' ELSE '' END AS f4,
       CASE WHEN blood_type  = '' THEN 'blood_type为空 '  ELSE '' END AS f5,
       CASE WHEN filepath    = '' THEN 'filepath为空 '    ELSE '' END AS f6
FROM customer
WHERE idcard='' OR room_no='' OR building_no='' OR contact_tel='' OR blood_type='' OR filepath='';

SELECT '=== 10. 已审批通过的退住申请，但客户仍为未删除状态（床位未释放）===' AS `section`;
SELECT bd.id AS backdown_id, bd.customer_id, bd.retreattype, bd.auditstatus,
       c.is_deleted AS customer_is_deleted, c.bed_id
FROM backdown bd
JOIN customer c ON bd.customer_id = c.id
WHERE bd.auditstatus = 1 AND bd.retreattype IN (0, 1) AND c.is_deleted = 0;

SELECT '=== 11. 各表行数总览 ===' AS `section`;
SELECT table_name, table_rows
FROM information_schema.tables
WHERE table_schema = 'center'
ORDER BY table_name;
