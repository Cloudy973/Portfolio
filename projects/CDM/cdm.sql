/*
 Navicat Premium Data Transfer

 Source Server         : localhost_3306
 Source Server Type    : MySQL
 Source Server Version : 80017
 Source Host           : localhost:3306
 Source Schema         : cdm

 Target Server Type    : MySQL
 Target Server Version : 80017
 File Encoding         : 65001

 Date: 15/12/2026 15:29:56
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for alert_tab
-- ----------------------------
DROP TABLE IF EXISTS `alert_tab`;
CREATE TABLE `alert_tab`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `resident_id` bigint(20) NOT NULL,
  `level` varchar(8) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '一级/二级/三级',
  `title` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `detail` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `status` varchar(8) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '待处置' COMMENT '待处置/已处置',
  `created_at` datetime NULL DEFAULT CURRENT_TIMESTAMP,
  `handled_at` datetime NULL DEFAULT NULL,
  `handle_action` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '处置动作',
  `handle_remark` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '处置备注',
  `handler` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '处置人',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_status`(`status` ASC, `level` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 20 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '预警' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of alert_tab
-- ----------------------------
INSERT INTO `alert_tab` VALUES (10, 5, '一级', '刘志强 血压 178/106', '收缩压 178 mmHg，伴头痛，需 30 分钟内确认处置', '已处置', '2026-12-15 09:20:35', '2026-12-15 15:10:29', '电话核实', '', '张医生');
INSERT INTO `alert_tab` VALUES (11, 7, '一级', '孙立平 血氧 89%', '血氧饱和度持续低于 90%，需立即联系', '待处置', '2026-12-15 09:20:35', NULL, NULL, NULL, NULL);
INSERT INTO `alert_tab` VALUES (12, 2, '二级', '李秀兰 空腹血糖 9.6', '连续两次空腹血糖高于上限，24 小时内处置', '待处置', '2026-12-15 09:20:35', NULL, NULL, NULL, NULL);
INSERT INTO `alert_tab` VALUES (13, 4, '三级', '陈美英 体重两周 +3.2 kg', '体重短期明显波动，纳入日常随访处理', '待处置', '2026-12-15 09:20:35', NULL, NULL, NULL, NULL);
INSERT INTO `alert_tab` VALUES (14, 1, '二级', '张建国 空腹血糖 7.3 mmol/L', '近 4 周空腹血糖均值偏高，今日复测 7.3 mmol/L，建议控制饮食并 1 周后复测', '待处置', '2026-12-15 15:12:47', NULL, NULL, NULL, NULL);
INSERT INTO `alert_tab` VALUES (15, 3, '三级', '王馨华 体重较上周 +2.1 kg', '体重 3 日内增加 2.1 kg，建议核实用药与饮食并安排复测', '待处置', '2026-12-15 15:12:47', NULL, NULL, NULL, NULL);
INSERT INTO `alert_tab` VALUES (16, 6, '二级', '赵桂芳 空腹血糖 9.1 mmol/L', '空腹血糖 9.1 mmol/L，HbA1c 8.3%，建议调整降糖方案', '待处置', '2026-12-15 15:12:47', NULL, NULL, NULL, NULL);
INSERT INTO `alert_tab` VALUES (17, 8, '三级', '周玉梅 血压 148/94 mmHg', '家庭自测血压 148/94 mmHg，高于目标值，建议复测', '待处置', '2026-12-15 15:12:47', NULL, NULL, NULL, NULL);
INSERT INTO `alert_tab` VALUES (18, 2, '三级', '李秀兰 HbA1c 7.9% 偏高', 'HbA1c 7.9%，高于目标 7.0%，建议加强饮食运动干预', '待处置', '2026-12-15 15:12:47', NULL, NULL, NULL, NULL);
INSERT INTO `alert_tab` VALUES (19, 4, '一级', '陈美英 血压 186/112 mmHg', '收缩压 186 mmHg 伴头晕，需 30 分钟内确认处置', '待处置', '2026-12-15 15:12:47', NULL, NULL, NULL, NULL);

-- ----------------------------
-- Table structure for body_metrics_tab
-- ----------------------------
DROP TABLE IF EXISTS `body_metrics_tab`;
CREATE TABLE `body_metrics_tab`  (
  `id` int(11) NOT NULL,
  `user_id` varchar(20) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL,
  `hypertension_high` int(11) NULL DEFAULT NULL,
  `hypotension_low` int(11) NULL DEFAULT NULL,
  `blood_sugar` float NULL DEFAULT NULL,
  `Measurement_Date` date NULL DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of body_metrics_tab
-- ----------------------------
INSERT INTO `body_metrics_tab` VALUES (1, '3232', 140, 80, 81, '2026-12-10');
INSERT INTO `body_metrics_tab` VALUES (2, '3232', 130, 85, 65, '2026-12-09');
INSERT INTO `body_metrics_tab` VALUES (3, '3232', 130, 80, 75, '2026-12-08');
INSERT INTO `body_metrics_tab` VALUES (4, '2121', 140, 80, 75, '2026-12-07');
INSERT INTO `body_metrics_tab` VALUES (5, '3232', 142, 88, 78.5, '2026-12-11');

-- ----------------------------
-- Table structure for consultation_tab
-- ----------------------------
DROP TABLE IF EXISTS `consultation_tab`;
CREATE TABLE `consultation_tab`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `consult_no` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '会诊单号',
  `resident_id` bigint(20) NOT NULL COMMENT '居民 id',
  `question` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '会诊问题',
  `apply_doctor` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '申请医生',
  `apply_time` datetime NULL DEFAULT NULL COMMENT '申请时间',
  `specialist` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '专科医生',
  `specialist_dept` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '专科科室',
  `deadline_time` datetime NULL DEFAULT NULL COMMENT '回复时限',
  `status` varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '待回复' COMMENT '待回复/已回复/已归档',
  `opinion` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '会诊意见',
  `replied_time` datetime NULL DEFAULT NULL COMMENT '回复时间',
  `created_at` datetime NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_consult_no`(`consult_no` ASC) USING BTREE,
  INDEX `idx_resident`(`resident_id` ASC) USING BTREE,
  INDEX `idx_status`(`status` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 4 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '远程会诊记录' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of consultation_tab
-- ----------------------------
INSERT INTO `consultation_tab` VALUES (1, 'C2026-0001', 7, '慢阻肺患者血氧 89%，是否需上调吸入激素剂量', '王医生', '2026-11-28 09:00:00', '周主任', '呼吸内科', '2026-11-28 21:00:00', '待回复', NULL, NULL, '2026-12-14 17:14:44');
INSERT INTO `consultation_tab` VALUES (2, 'C2026-0002', 6, '二甲双胍联合 SGLT-2 抑制剂是否合适', '王医生', '2026-11-25 10:00:00', '赵医生', '内分泌科', '2026-11-26 10:00:00', '已回复', 'eGFR 正常，可加用达格列净 10 mg 每日 1 次；注意泌尿系感染与酮症风险，1 个月后复查肾功能', '2026-11-25 16:20:00', '2026-12-14 17:14:44');
INSERT INTO `consultation_tab` VALUES (3, 'C2026-0003', 3, '血压波动是否需要调整用药', '王医生', '2026-11-20 15:00:00', '李主任', '心内科', '2026-11-21 15:00:00', '已归档', '暂不调整方案，继续家庭血压监测，2 周后复诊评估', '2026-11-20 17:30:00', '2026-12-14 17:14:44');

-- ----------------------------
-- Table structure for followup_record_tab
-- ----------------------------
DROP TABLE IF EXISTS `followup_record_tab`;
CREATE TABLE `followup_record_tab`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `resident_id` bigint(20) NOT NULL,
  `plan_id` bigint(20) NULL DEFAULT NULL,
  `seq` int(11) NULL DEFAULT 1 COMMENT '第几次随访',
  `way` varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '电话/面访/家访/在线',
  `followup_time` datetime NULL DEFAULT NULL,
  `doctor` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `symptom` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '症状询问',
  `bp` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '本次血压',
  `bp_avg` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '近 3 日均值',
  `medication` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '用药执行',
  `adverse` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '不良反应',
  `lifestyle` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '生活方式',
  `conclusion` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '评估结论',
  `action` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '处置措施',
  `result` varchar(8) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '达标/未达标',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_resident`(`resident_id` ASC, `followup_time` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 990494723 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '随访记录' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of followup_record_tab
-- ----------------------------
INSERT INTO `followup_record_tab` VALUES (1, 1, 1, 4, '电话', '2026-11-28 09:30:00', '王医生', '头昏、胸闷、夜尿 2 次', '142/88', '145/90', '氨氯地平按时服用；二甲双胍漏服 2 次', '无', '食盐偏多，运动每周 2 次', '血压未达标，依从性一般', '加量至 10 mg，强化限盐教育', '未达标');
INSERT INTO `followup_record_tab` VALUES (2, 1, 1, 3, '电话', '2026-11-20 09:32:00', '王医生', '头昏、胸闷、夜尿 2 次', '142/88', '145/90', '氨氯地平按时服用；二甲双胍漏服 2 次', '无', '食盐偏多，运动每周 2 次', '血压未达标，依从性一般', '加量至 10 mg，强化限盐教育', '未达标');
INSERT INTO `followup_record_tab` VALUES (3, 1, 1, 2, '电话', '2026-11-14 10:05:00', '王医生', '偶有头昏', '150/92', '148/92', '按时服药', '无', '运动每周 2 次', '未达标', '继续当前方案，2 周后复测', '未达标');
INSERT INTO `followup_record_tab` VALUES (4, 1, 1, 1, '面访', '2026-10-30 15:20:00', '王医生', '无明显不适', '138/86', '139/87', '按时服药', '无', '食盐偏多', '达标', '维持方案', '达标');

-- ----------------------------
-- Table structure for followup_task_tab
-- ----------------------------
DROP TABLE IF EXISTS `followup_task_tab`;
CREATE TABLE `followup_task_tab`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `resident_id` bigint(20) NOT NULL,
  `task_time` datetime NOT NULL,
  `task_type` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '电话随访/面访/预警处置/报告解读',
  `content` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `status` varchar(8) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '待办' COMMENT '待办/紧急/已完成',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_time`(`task_time` ASC) USING BTREE,
  INDEX `idx_status`(`status` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1187627011 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '随访与处置任务' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of followup_task_tab
-- ----------------------------
INSERT INTO `followup_task_tab` VALUES (1, 1, '2026-12-15 09:30:00', '电话随访', '张建国 · 电话随访（第 3 次）', '待办');
INSERT INTO `followup_task_tab` VALUES (2, 5, '2026-12-15 10:00:00', '预警处置', '刘志强 · 一级预警处置', '紧急');
INSERT INTO `followup_task_tab` VALUES (3, 4, '2026-12-15 14:00:00', '报告解读', '陈美英 · 报告解读与复测', '待办');
INSERT INTO `followup_task_tab` VALUES (4, 3, '2026-12-15 16:30:00', '面访', '王馨华 · 季度面访', '待办');

-- ----------------------------
-- Table structure for health_report_tab
-- ----------------------------
DROP TABLE IF EXISTS `health_report_tab`;
CREATE TABLE `health_report_tab`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `resident_id` bigint(20) NOT NULL,
  `report_type` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '报告类型',
  `org` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '出具机构',
  `report_date` date NULL DEFAULT NULL,
  `page_count` int(11) NULL DEFAULT 1,
  `file_url` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `status` varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '待校对' COMMENT '待校对/已归档/已退回',
  `avg_confidence` decimal(4, 2) NULL DEFAULT NULL COMMENT '平均置信度',
  `created_at` datetime NULL DEFAULT CURRENT_TIMESTAMP,
  `original_text` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '报告原件文本',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_resident`(`resident_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 10 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '健康报告' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of health_report_tab
-- ----------------------------
INSERT INTO `health_report_tab` VALUES (1, 1, '体检报告', '市第一人民医院', '2026-11-18', 12, '/reports/2026/11/R2024001836-1118.pdf', '已归档', 0.86, '2026-12-14 15:34:46', '市第一人民医院 健康体检报告\n姓名：张建国　性别：男　年龄：68　体检日期：2026-11-18\n一、一般检查：身高 172 cm　体重 72.6 kg　BMI 26.4　腰围 96 cm\n二、血压：142 / 88 mmHg\n三、血常规：白细胞 6.2 × 10⁹/L　血红蛋白 142 g/L\n四、生化：空腹血糖 7.8 mmol/L　HbA1c 7.6%\n五、血脂：总胆固醇 5.4 mmol/L　LDL-C 3.12 mmol/L\n六、肾功能：肌酐 96 μmol/L　eGFR 68 mL/min\n七、尿常规：尿蛋白 ±　尿微量白蛋白 62 mg/g\n八、心电图：窦性心律，左室高电压\n九、腹部超声：脂肪肝（轻度）\n结论：高血压 2 级；2 型糖尿病，血糖控制欠佳；血脂异常；轻度脂肪肝。\n报告医生：李××　报告日期：2026-11-18');
INSERT INTO `health_report_tab` VALUES (2, 1, '体检报告', '城东社区卫生服务中心', '2026-10-18', 8, '/reports/2026/10/R2024001836-1018.pdf', '已归档', 0.82, '2026-12-15 10:05:27', '城东社区卫生服务中心 健康体检报告\n姓名：张建国　性别：男　年龄：68　体检日期：2026-10-18\n一、一般检查：身高 172 cm　体重 73.2 kg　BMI 26.6\n二、血压：142 / 88 mmHg\n三、生化：空腹血糖 8.1 mmol/L　HbA1c 7.8%\n四、血脂：LDL-C 3.30 mmol/L\n五、心电图：窦性心律\n结论：血压、血糖控制欠佳，建议继续当前用药，2 周后复查。\n报告医生：周××　报告日期：2026-10-18');
INSERT INTO `health_report_tab` VALUES (3, 1, '生化检验报告', '市第一人民医院', '2026-09-20', 2, '/reports/2026/09/R2024001836-0920.pdf', '已退回', 0.91, '2026-12-15 10:05:27', '市第一人民医院 生化检验报告\n姓名：张建国　性别：男　年龄：68　检验日期：2026-09-20\n一、空腹血糖：8.4 mmol/L\n二、HbA1c：8.0%\n三、LDL-C：3.50 mmol/L\n四、肾功能：肌酐 92 μmol/L　eGFR 72 mL/min\n结论：血糖、血脂偏高，建议内分泌科随诊，3 个月复查 HbA1c。\n检验医生：王××　报告日期：2026-09-20');
INSERT INTO `health_report_tab` VALUES (4, 2, '检验报告', '市第一人民医院', '2026-11-20', 2, '/reports/2026/11/R20241120-01.pdf', '待校对', 0.92, '2026-12-15 15:12:08', '市第一人民医院 检验报告\n姓名：李秀兰　性别：女　年龄：62　检验日期：2026-11-20\n一、空腹血糖：8.2 mmol/L\n二、HbA1c：7.9%\n三、LDL-C：3.42 mmol/L\n四、肌酐：78 μmol/L　eGFR 92 mL/min\n五、尿微量白蛋白：48 mg/g\n结论：血糖控制欠佳，尿微量白蛋白轻度升高，建议 2 周后复查。\n检验医生：王××　报告日期：2026-11-20');
INSERT INTO `health_report_tab` VALUES (5, 5, '体检报告', '城东社区卫生服务中心', '2026-11-25', 10, '/reports/2026/11/R20241125-01.pdf', '已归档', 0.85, '2026-12-15 15:12:08', '城东社区卫生服务中心 健康体检报告\n姓名：刘志强　性别：男　年龄：71　体检日期：2026-11-25\n一、血压：168 / 96 mmHg\n二、肾功能：肌酐 142 μmol/L　eGFR 54 mL/min\n三、尿常规：尿蛋白 +\n四、一般检查：BMI 27.8 kg/m²\n五、血钾：5.1 mmol/L\n结论：高血压 3 级，慢性肾脏病 3 期，建议上级医院肾内科随诊。\n报告医生：周××　报告日期：2026-11-25');
INSERT INTO `health_report_tab` VALUES (6, 4, '影像报告', '市第一人民医院', '2026-11-10', 1, '/reports/2026/11/R20241110-01.pdf', '待校对', 0.88, '2026-12-15 15:12:08', '市第一人民医院 影像检查报告\n姓名：陈美英　性别：女　年龄：59　检查日期：2026-11-10\n一、腹部超声：脂肪肝（中度）\n二、颈动脉超声：双侧内中膜增厚\n三、心电图：窦性心律，未见明显异常\n结论：脂肪肝（中度）、颈动脉内中膜增厚，建议控制体重、复查血脂。\n检查医生：赵××　报告日期：2026-11-10');
INSERT INTO `health_report_tab` VALUES (7, 3, '门诊病历', '城东社区卫生服务中心', '2026-11-18', 1, '/reports/2026/11/R20241118-01.pdf', '待校对', 0.80, '2026-12-15 15:12:08', '城东社区卫生服务中心 门诊病历\n姓名：王馨华　性别：女　年龄：55　就诊日期：2026-11-18\n主诉：头晕、乏力 3 天。\n查体：血压 148/92 mmHg，心率 82 次/分。\n诊断：原发性高血压 1 级。\n处方：氨氯地平 5 mg 每日 1 次。\n医嘱：低盐饮食，2 周后复诊。\n接诊医生：李××');
INSERT INTO `health_report_tab` VALUES (8, 7, '出院小结', '市第一人民医院', '2026-10-28', 3, '/reports/2026/10/R20241028-01.pdf', '待校对', 0.86, '2026-12-15 15:12:08', '市第一人民医院 出院小结\n姓名：孙立平　性别：男　年龄：66　入院日期：2026-10-20　出院日期：2026-10-28\n入院诊断：慢阻肺急性加重。\n出院诊断：慢阻肺稳定期。\n住院经过：抗感染、雾化吸入、氧疗后症状好转。\n出院血氧：92%（未吸氧）。\n出院用药：噻托溴铵 18 μg 每日 1 次。\n出院医嘱：2 周后呼吸科复诊，家庭氧疗，戒烟。\n主治医生：吴××');
INSERT INTO `health_report_tab` VALUES (9, 6, '检验报告', '城东社区卫生服务中心', '2026-11-22', 2, '/reports/2026/11/R20241122-01.pdf', '待校对', 0.90, '2026-12-15 15:12:08', '城东社区卫生服务中心 检验报告\n姓名：赵桂芳　性别：女　年龄：60　检验日期：2026-11-22\n一、空腹血糖：9.1 mmol/L\n二、HbA1c：8.3%\n三、尿糖：+\n四、肌酐：72 μmol/L\n结论：2 型糖尿病血糖控制不佳，建议调整降糖方案。\n检验医生：周××');

-- ----------------------------
-- Table structure for intervention_plan_tab
-- ----------------------------
DROP TABLE IF EXISTS `intervention_plan_tab`;
CREATE TABLE `intervention_plan_tab`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `resident_id` bigint(20) NOT NULL,
  `template_name` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '病种模板',
  `version` varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '方案版本',
  `effective_date` date NULL DEFAULT NULL COMMENT '生效日期',
  `doctor` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '责任医生',
  `status` varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '生效中',
  `created_at` datetime NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_resident`(`resident_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 2 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '干预计划' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of intervention_plan_tab
-- ----------------------------
INSERT INTO `intervention_plan_tab` VALUES (1, 1, '高血压合并糖尿病（红色）', 'V3', '2026-11-28', '王医生', '生效中', '2026-12-14 15:34:46');

-- ----------------------------
-- Table structure for lifestyle_tab
-- ----------------------------
DROP TABLE IF EXISTS `lifestyle_tab`;
CREATE TABLE `lifestyle_tab`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `resident_id` bigint(20) NOT NULL,
  `smoking` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '吸烟状态',
  `drinking` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '饮酒频率与量',
  `diet` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '膳食结构',
  `exercise` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '运动类型与频次',
  `sleep` varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '睡眠时长',
  `mental` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '心理自评',
  `assessed_at` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '评估时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_resident`(`resident_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 9 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '生活方式评估' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of lifestyle_tab
-- ----------------------------
INSERT INTO `lifestyle_tab` VALUES (1, 1, '不吸烟', '每周 2 次，每次约 2 两白酒', '食盐偏多（日均 11 g），蔬菜摄入不足', '每周 2 次散步，每次 30 分钟', '6 小时', '一般', '2026-11-27 09:00:00');
INSERT INTO `lifestyle_tab` VALUES (2, 2, '不吸烟', '不饮酒', '饮食清淡，规律三餐', '每周 3 次快走，每次 30 分钟', '7 小时', '良好', '2026-11-20 10:00:00');
INSERT INTO `lifestyle_tab` VALUES (3, 3, '不吸烟', '不饮酒', '口味偏咸，爱吃腌制品', '每周 1 次广场舞', '6.5 小时', '良好', '2026-11-12 09:00:00');
INSERT INTO `lifestyle_tab` VALUES (4, 4, '不吸烟', '偶尔饮酒（每月 1 次）', '高脂饮食，蔬菜摄入少', '几乎不运动', '7 小时', '一般', '2026-11-18 15:00:00');
INSERT INTO `lifestyle_tab` VALUES (5, 5, '吸烟 20 支/日', '每日饮酒约 2 两', '高盐饮食，喜食咸菜', '很少运动', '5.5 小时', '一般', '2026-11-27 10:00:00');
INSERT INTO `lifestyle_tab` VALUES (6, 6, '不吸烟', '不饮酒', '控制饮食，粗细搭配', '每周 3 次步行，每次 40 分钟', '7 小时', '良好', '2026-11-10 09:00:00');
INSERT INTO `lifestyle_tab` VALUES (7, 7, '已戒烟 3 年', '不饮酒', '饮食清淡', '每周 2 次呼吸操', '7 小时', '良好', '2026-11-15 09:00:00');
INSERT INTO `lifestyle_tab` VALUES (8, 8, '不吸烟', '不饮酒', '口味偏咸', '每周 2 次散步，每次 30 分钟', '6.5 小时', '良好', '2026-11-08 09:00:00');

-- ----------------------------
-- Table structure for plan_section_tab
-- ----------------------------
DROP TABLE IF EXISTS `plan_section_tab`;
CREATE TABLE `plan_section_tab`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `plan_id` bigint(20) NOT NULL,
  `section` varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '分节：指标目标/监测计划/用药计划/饮食处方/运动处方/随访安排',
  `sort_no` int(11) NULL DEFAULT 0,
  `content` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_plan`(`plan_id` ASC, `section` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1456062466 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '干预计划分节' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of plan_section_tab
-- ----------------------------
INSERT INTO `plan_section_tab` VALUES (864665601, 1, '指标目标', 1, '血压 < 140/90 mmHg');
INSERT INTO `plan_section_tab` VALUES (894025729, 1, '指标目标', 2, '空腹血糖 4.4 - 7.0 mmol/L');
INSERT INTO `plan_section_tab` VALUES (956940289, 1, '指标目标', 3, 'HbA1c < 7.0%（3 个月）');
INSERT INTO `plan_section_tab` VALUES (956940290, 1, '监测计划', 1, '血压 每日 1 次（晨起）');
INSERT INTO `plan_section_tab` VALUES (1024049153, 1, '监测计划', 2, '血糖 每周 3 次（空腹 / 餐后交替）');
INSERT INTO `plan_section_tab` VALUES (1024049154, 1, '监测计划', 3, '体重 每周 1 次');
INSERT INTO `plan_section_tab` VALUES (1095352321, 1, '用药计划', 1, '氨氯地平 5 mg 每日 1 次');
INSERT INTO `plan_section_tab` VALUES (1154072578, 1, '用药计划', 2, '二甲双胍 0.5 g 每日 2 次');
INSERT INTO `plan_section_tab` VALUES (1154072579, 1, '饮食处方', 1, '限盐 < 5 g/日，忌腌制食品');
INSERT INTO `plan_section_tab` VALUES (1216987138, 1, '饮食处方', 2, '主食 200 g/日，粗细搭配');
INSERT INTO `plan_section_tab` VALUES (1284096002, 1, '运动处方', 1, '快走 30 分钟，每周 5 次');
INSERT INTO `plan_section_tab` VALUES (1284096003, 1, '运动处方', 2, '抗阻训练 每周 2 次');
INSERT INTO `plan_section_tab` VALUES (1347010561, 1, '随访安排', 1, '电话随访 每 2 周（下次 12-06）');
INSERT INTO `plan_section_tab` VALUES (1347010562, 1, '随访安排', 2, '复诊 每月 1 次');

-- ----------------------------
-- Table structure for referral_tab
-- ----------------------------
DROP TABLE IF EXISTS `referral_tab`;
CREATE TABLE `referral_tab`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `referral_no` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '转诊单号',
  `resident_id` bigint(20) NOT NULL COMMENT '居民 id',
  `reason` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '转诊原因',
  `urgency` varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '普通' COMMENT '紧急程度：普通/紧急',
  `target_org` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '目标机构',
  `target_dept` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '目标科室',
  `measures` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '已采取措施',
  `status` varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '待接收' COMMENT '待接收/已接收/已回写/已回归',
  `apply_doctor` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '发起医生',
  `apply_time` datetime NULL DEFAULT NULL COMMENT '发起时间',
  `receive_doctor` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '接诊医生',
  `receive_time` datetime NULL DEFAULT NULL COMMENT '接收时间',
  `reply_conclusion` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '接诊结论',
  `reply_exam` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '检查结果',
  `reply_advice` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '治疗建议',
  `reply_time` datetime NULL DEFAULT NULL COMMENT '回写时间',
  `return_time` datetime NULL DEFAULT NULL COMMENT '回归时间',
  `created_at` datetime NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_referral_no`(`referral_no` ASC) USING BTREE,
  INDEX `idx_resident`(`resident_id` ASC) USING BTREE,
  INDEX `idx_status`(`status` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 5 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '转诊单' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of referral_tab
-- ----------------------------
INSERT INTO `referral_tab` VALUES (1, 'R2026-0001', 1, '血压控制不佳，3 种降压药联合仍未达标，疑继发性高血压', '紧急', '市第一人民医院', '心内科', '已加用氨氯地平 10 mg，嘱限盐、家庭血压监测', '已回归', '王医生', '2026-11-18 09:20:00', '李主任', '2026-11-18 10:05:00', '原发性高血压 3 级（很高危），双肾动脉狭窄已排除', '双肾动脉超声正常；血钾 3.9 mmol/L；醛固酮/肾素比值正常', '维持氨氯地平 10 mg + 缬沙坦 80 mg，2 周后复诊；6 个月复查肾功能', '2026-11-19 15:40:00', '2026-11-20 08:30:00', '2026-12-14 17:14:44');
INSERT INTO `referral_tab` VALUES (2, 'R2026-0002', 5, '血压 178/106 mmHg 伴头痛，肌酐升高，需评估 CKD 分期', '紧急', '市第一人民医院', '肾内科', '临时口服卡托普利，转诊途中持续监测血压', '待接收', '王医生', '2026-11-28 11:10:00', NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2026-12-14 17:14:44');
INSERT INTO `referral_tab` VALUES (3, 'R2026-0003', 4, '血脂异常合并肥胖，需评估他汀类药物选择与剂量', '普通', '市第一人民医院', '内分泌科', '已进行低脂饮食教育，完善血脂四项', '已接收', '王医生', '2026-11-27 14:30:00', '赵医生', '2026-11-27 16:00:00', NULL, NULL, NULL, NULL, NULL, '2026-12-14 17:14:44');
INSERT INTO `referral_tab` VALUES (4, 'R2026-0004', 2, '空腹血糖 9.6 mmol/L，口服药控制不佳', '普通', '市第一人民医院', '内分泌科', '二甲双胍加量至 1 g 每日 2 次', '已回写', '王医生', '2026-11-26 10:00:00', '赵医生', '2026-11-26 11:20:00', '2 型糖尿病，血糖控制不佳', 'HbA1c 8.1%，尿微量白蛋白 28 mg/g', '加用格列美脲 2 mg 每日 1 次，2 周后复查空腹血糖', '2026-11-27 09:10:00', NULL, '2026-12-14 17:14:44');

-- ----------------------------
-- Table structure for report_item_tab
-- ----------------------------
DROP TABLE IF EXISTS `report_item_tab`;
CREATE TABLE `report_item_tab`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `report_id` bigint(20) NOT NULL,
  `item_name` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '项目名称',
  `item_code` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '标准指标编码',
  `item_value` varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '结果',
  `unit` varchar(12) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `ref_range` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '参考范围',
  `confidence` varchar(4) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '置信度：高/中/低',
  `status` varchar(8) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '状态：偏高/正常/偏低/待校对',
  `sort_no` int(11) NULL DEFAULT 0,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_report`(`report_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 77 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '报告结构化指标' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of report_item_tab
-- ----------------------------
INSERT INTO `report_item_tab` VALUES (1, 1, '空腹血糖', 'glucose', '7.8', 'mmol/L', '3.9-6.1', '高', '偏高', 1);
INSERT INTO `report_item_tab` VALUES (2, 1, 'HbA1c', 'hba1c', '7.6', '%', '4.0-6.0', '高', '偏高', 2);
INSERT INTO `report_item_tab` VALUES (3, 1, 'LDL-C', 'ldl', '3.12', 'mmol/L', '0-3.37', '高', '偏高', 3);
INSERT INTO `report_item_tab` VALUES (4, 1, '肌酐', 'scr', '96', 'μmol/L', '57-97', '中', '正常', 4);
INSERT INTO `report_item_tab` VALUES (5, 1, 'eGFR', 'egfr', '68', 'mL/min', '>90', '中', '偏低', 5);
INSERT INTO `report_item_tab` VALUES (6, 1, '尿微量白蛋白', 'mAlb', '62', 'mg/g', '0-30', '低', '待校对', 6);
INSERT INTO `report_item_tab` VALUES (7, 1, 'BMI', 'bmi', '26.4', 'kg/m²', '18.5-24', '高', '超高', 7);
INSERT INTO `report_item_tab` VALUES (8, 1, '收缩压', 'bp_sys', '142', 'mmHg', '90-139', '高', '偏高', 8);
INSERT INTO `report_item_tab` VALUES (9, 1, '舒张压', 'bp_dia', '88', 'mmHg', '60-89', '高', '正常', 9);
INSERT INTO `report_item_tab` VALUES (10, 2, '空腹血糖', 'glucose', '8.1', 'mmol/L', '3.9-6.1', '高', '偏高', 1);
INSERT INTO `report_item_tab` VALUES (11, 2, 'HbA1c', 'hba1c', '7.8', '%', '4.0-6.0', '高', '偏高', 2);
INSERT INTO `report_item_tab` VALUES (12, 2, '收缩压', 'bp_sys', '142', 'mmHg', '90-139', '高', '偏高', 3);
INSERT INTO `report_item_tab` VALUES (13, 2, '舒张压', 'bp_dia', '88', 'mmHg', '60-89', '高', '正常', 4);
INSERT INTO `report_item_tab` VALUES (14, 3, '空腹血糖', 'glucose', '8.4', 'mmol/L', '3.9-6.1', '中', '偏高', 1);
INSERT INTO `report_item_tab` VALUES (15, 3, 'HbA1c', 'hba1c', '8.0', '%', '4.0-6.0', '中', '偏高', 2);
INSERT INTO `report_item_tab` VALUES (16, 3, 'LDL-C', 'ldl', '3.50', 'mmol/L', '0-3.37', '中', '偏高', 3);
INSERT INTO `report_item_tab` VALUES (47, 4, '空腹血糖', 'glucose', '8.2', 'mmol/L', '3.9-6.1', '高', '偏高', 1);
INSERT INTO `report_item_tab` VALUES (48, 4, 'HbA1c', 'hba1c', '7.9', '%', '4.0-6.0', '高', '偏高', 2);
INSERT INTO `report_item_tab` VALUES (49, 4, 'LDL-C', 'ldl', '3.42', 'mmol/L', '0-3.37', '中', '偏高', 3);
INSERT INTO `report_item_tab` VALUES (50, 4, '肌酐', 'creatinine', '78', 'μmol/L', '41-111', '高', '正常', 4);
INSERT INTO `report_item_tab` VALUES (51, 4, 'eGFR', 'egfr', '92', 'mL/min', '>90', '中', '正常', 5);
INSERT INTO `report_item_tab` VALUES (52, 4, '尿微量白蛋白', 'uacr', '48', 'mg/g', '0-30', '低', '待校对', 6);
INSERT INTO `report_item_tab` VALUES (53, 5, '收缩压', 'bp_sys', '168', 'mmHg', '90-139', '高', '偏高', 1);
INSERT INTO `report_item_tab` VALUES (54, 5, '舒张压', 'bp_dia', '96', 'mmHg', '60-89', '高', '偏高', 2);
INSERT INTO `report_item_tab` VALUES (55, 5, '肌酐', 'creatinine', '142', 'μmol/L', '41-111', '高', '偏高', 3);
INSERT INTO `report_item_tab` VALUES (56, 5, 'eGFR', 'egfr', '54', 'mL/min', '>90', '中', '偏低', 4);
INSERT INTO `report_item_tab` VALUES (57, 5, '尿蛋白', 'up', '+', '', '阴性', '低', '待校对', 5);
INSERT INTO `report_item_tab` VALUES (58, 5, 'BMI', 'bmi', '27.8', 'kg/m²', '18.5-23.9', '高', '偏高', 6);
INSERT INTO `report_item_tab` VALUES (59, 5, '血钾', 'k', '5.1', 'mmol/L', '3.5-5.3', '中', '正常', 7);
INSERT INTO `report_item_tab` VALUES (60, 6, '腹部超声', 'us_abdomen', '脂肪肝（中度）', '', '—', '高', '偏高', 1);
INSERT INTO `report_item_tab` VALUES (61, 6, '颈动脉超声', 'us_carotid', '内中膜增厚', '', '—', '中', '偏高', 2);
INSERT INTO `report_item_tab` VALUES (62, 6, '心电图', 'ecg', '窦性心律', '', '—', '高', '正常', 3);
INSERT INTO `report_item_tab` VALUES (63, 7, '血压', 'bp', '148/92', 'mmHg', '90-139/60-89', '中', '偏高', 1);
INSERT INTO `report_item_tab` VALUES (64, 7, '心率', 'hr', '82', '次/分', '60-100', '高', '正常', 2);
INSERT INTO `report_item_tab` VALUES (65, 7, '主诉', 'chief', '头晕、乏力 3 天', '', '—', '高', '正常', 3);
INSERT INTO `report_item_tab` VALUES (66, 7, '诊断', 'diag', '原发性高血压 1 级', '', '—', '高', '正常', 4);
INSERT INTO `report_item_tab` VALUES (67, 7, '处方', 'rx', '氨氯地平 5 mg 每日 1 次', '', '—', '高', '正常', 5);
INSERT INTO `report_item_tab` VALUES (68, 8, '入院诊断', 'diag_in', '慢阻肺急性加重', '', '—', '高', '正常', 1);
INSERT INTO `report_item_tab` VALUES (69, 8, '出院诊断', 'diag_out', '慢阻肺稳定期', '', '—', '高', '正常', 2);
INSERT INTO `report_item_tab` VALUES (70, 8, '血氧饱和度', 'spo2', '92', '%', '95-100', '中', '偏低', 3);
INSERT INTO `report_item_tab` VALUES (71, 8, '出院用药', 'rx_out', '噻托溴铵 18μg qd', '', '—', '高', '正常', 4);
INSERT INTO `report_item_tab` VALUES (72, 8, '复诊时间', 'revisit', '2 周后呼吸科复诊', '', '—', '中', '正常', 5);
INSERT INTO `report_item_tab` VALUES (73, 9, '空腹血糖', 'glucose', '9.1', 'mmol/L', '3.9-6.1', '高', '偏高', 1);
INSERT INTO `report_item_tab` VALUES (74, 9, 'HbA1c', 'hba1c', '8.3', '%', '4.0-6.0', '高', '偏高', 2);
INSERT INTO `report_item_tab` VALUES (75, 9, '尿糖', 'uglu', '+', '', '阴性', '高', '偏高', 3);
INSERT INTO `report_item_tab` VALUES (76, 9, '肌酐', 'creatinine', '72', 'μmol/L', '41-111', '高', '正常', 4);

-- ----------------------------
-- Table structure for resident_change_log
-- ----------------------------
DROP TABLE IF EXISTS `resident_change_log`;
CREATE TABLE `resident_change_log`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `resident_id` bigint(20) NOT NULL,
  `field_name` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '字段英文名',
  `field_label` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '字段中文名',
  `old_value` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '修改前',
  `new_value` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '修改后',
  `operator` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '操作人',
  `change_reason` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '修改原因',
  `changed_at` datetime NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_resident`(`resident_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '档案变更记录' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of resident_change_log
-- ----------------------------

-- ----------------------------
-- Table structure for resident_tab
-- ----------------------------
DROP TABLE IF EXISTS `resident_tab`;
CREATE TABLE `resident_tab`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `resident_no` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '档案号',
  `name` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '姓名',
  `gender` char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '性别：男/女',
  `birth_date` date NOT NULL COMMENT '出生日期',
  `id_card` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '身份证号（脱敏存储）',
  `phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '手机号（脱敏存储）',
  `nation` varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '汉族' COMMENT '民族',
  `address` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '现住址',
  `occupation` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '职业',
  `education` varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '文化程度',
  `marital_status` varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '婚姻状况',
  `insurance_type` varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '医保类型',
  `risk_level` varchar(4) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT '绿' COMMENT '风险分层：红/黄/绿',
  `disease_summary` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '主要诊断摘要',
  `signed` tinyint(4) NULL DEFAULT 1 COMMENT '是否签约：1 是 0 否',
  `status` varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '在管' COMMENT '档案状态：在管/待随访/待复测/预警中/失访',
  `last_bp` varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '最近血压（冗余展示）',
  `last_followup_date` date NULL DEFAULT NULL COMMENT '最近随访日期',
  `updated_at` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_resident_no`(`resident_no` ASC) USING BTREE,
  INDEX `idx_risk`(`risk_level` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 9 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '居民主索引与档案摘要' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of resident_tab
-- ----------------------------
INSERT INTO `resident_tab` VALUES (1, 'R2024001836', '张建国', '男', '1958-03-12', '4107********2317', '138****6621', '汉族', '和平社区 3 号楼 402 室', '退休', '初中', '已婚', '职工医保', '红', '高血压 2 级 · 糖尿病', 1, '待随访', '142/88', '2026-12-15', '2026-12-14 15:34:46');
INSERT INTO `resident_tab` VALUES (2, 'R2024001841', '李秀兰', '女', '1962-07-08', '4107********4562', '139****3308', '汉族', '和平社区 5 号楼 201 室', '退休', '高中', '丧偶', '居民医保', '黄', '2 型糖尿病', 1, '待随访', '— / 空腹 7.8', '2026-11-20', '2026-12-14 15:34:46');
INSERT INTO `resident_tab` VALUES (3, 'R2024001852', '王馨华', '女', '1955-02-19', '4107********7789', '137****2276', '汉族', '东城社区 12 号楼 601 室', '退休', '中专', '已婚', '职工医保', '绿', '高血压 1 级', 1, '在管', '132/82', '2026-11-12', '2026-12-14 15:34:46');
INSERT INTO `resident_tab` VALUES (4, 'R2024001863', '陈美英', '女', '1968-11-03', '4107********1234', '136****9981', '汉族', '西关社区 8 号楼 302 室', '个体', '高中', '已婚', '居民医保', '黄', '血脂异常 · 肥胖', 1, '待复测', '138/86', '2026-11-18', '2026-12-14 15:34:46');
INSERT INTO `resident_tab` VALUES (5, 'R2024001874', '刘志强', '男', '1950-05-21', '4107********8890', '135****4412', '汉族', '南湖社区 2 号楼 101 室', '退休', '小学', '已婚', '职工医保', '红', '高血压 3 级 · CKD3 期', 1, '预警中', '168/96', '2026-11-27', '2026-12-14 15:34:46');
INSERT INTO `resident_tab` VALUES (6, 'R2024001885', '赵桂芳', '女', '1959-09-14', '4107********5566', '138****7734', '汉族', '东城社区 4 号楼 503 室', '退休', '初中', '已婚', '居民医保', '绿', '2 型糖尿病', 1, '在管', '— / 空腹 6.4', '2026-11-10', '2026-12-14 15:34:46');
INSERT INTO `resident_tab` VALUES (7, 'R2024001896', '孙立平', '男', '1948-12-02', '4107********3321', '139****6650', '汉族', '西关社区 6 号楼 202 室', '退休', '初中', '已婚', '职工医保', '绿', '慢阻肺', 1, '待随访', '126/78', '2026-11-15', '2026-12-14 15:34:46');
INSERT INTO `resident_tab` VALUES (8, 'R2024001907', '周玉梅', '女', '1963-04-25', '4107********6612', '137****1188', '汉族', '和平社区 9 号楼 801 室', '退休', '高中', '已婚', '居民医保', '绿', '高血压 1 级', 1, '在管', '128/80', '2026-11-08', '2026-12-14 15:34:46');

-- ----------------------------
-- Table structure for vital_record_tab
-- ----------------------------
DROP TABLE IF EXISTS `vital_record_tab`;
CREATE TABLE `vital_record_tab`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `resident_id` bigint(20) NOT NULL COMMENT '居民 id',
  `indicator` varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '指标：bp_sys/bp_dia/glucose/hba1c/ldl/weight/waist',
  `value` decimal(6, 2) NOT NULL COMMENT '测量值',
  `unit` varchar(12) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '单位',
  `measured_at` datetime NOT NULL COMMENT '测量时间',
  `source` varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT 'device' COMMENT '来源：device/bluetooth/manual/report',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_resident_time`(`resident_id` ASC, `measured_at` ASC) USING BTREE,
  INDEX `idx_indicator`(`indicator` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 75 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '体征时序数据' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of vital_record_tab
-- ----------------------------
INSERT INTO `vital_record_tab` VALUES (1, 1, 'bp_sys', 166.00, 'mmHg', '2026-08-01 08:10:00', 'device');
INSERT INTO `vital_record_tab` VALUES (2, 1, 'bp_dia', 104.00, 'mmHg', '2026-08-01 08:10:00', 'device');
INSERT INTO `vital_record_tab` VALUES (3, 1, 'bp_sys', 162.00, 'mmHg', '2026-08-15 08:05:00', 'device');
INSERT INTO `vital_record_tab` VALUES (4, 1, 'bp_dia', 101.00, 'mmHg', '2026-08-15 08:05:00', 'device');
INSERT INTO `vital_record_tab` VALUES (5, 1, 'bp_sys', 158.00, 'mmHg', '2026-08-29 08:20:00', 'device');
INSERT INTO `vital_record_tab` VALUES (6, 1, 'bp_dia', 98.00, 'mmHg', '2026-08-29 08:20:00', 'device');
INSERT INTO `vital_record_tab` VALUES (7, 1, 'bp_sys', 152.00, 'mmHg', '2026-09-12 08:15:00', 'device');
INSERT INTO `vital_record_tab` VALUES (8, 1, 'bp_dia', 94.00, 'mmHg', '2026-09-12 08:15:00', 'device');
INSERT INTO `vital_record_tab` VALUES (9, 1, 'bp_sys', 149.00, 'mmHg', '2026-09-26 08:00:00', 'device');
INSERT INTO `vital_record_tab` VALUES (10, 1, 'bp_dia', 92.00, 'mmHg', '2026-09-26 08:00:00', 'device');
INSERT INTO `vital_record_tab` VALUES (11, 1, 'bp_sys', 148.00, 'mmHg', '2026-10-10 08:30:00', 'device');
INSERT INTO `vital_record_tab` VALUES (12, 1, 'bp_dia', 91.00, 'mmHg', '2026-10-10 08:30:00', 'device');
INSERT INTO `vital_record_tab` VALUES (13, 1, 'bp_sys', 146.00, 'mmHg', '2026-10-24 08:10:00', 'device');
INSERT INTO `vital_record_tab` VALUES (14, 1, 'bp_dia', 90.00, 'mmHg', '2026-10-24 08:10:00', 'device');
INSERT INTO `vital_record_tab` VALUES (15, 1, 'bp_sys', 145.00, 'mmHg', '2026-11-07 08:25:00', 'device');
INSERT INTO `vital_record_tab` VALUES (16, 1, 'bp_dia', 89.00, 'mmHg', '2026-11-07 08:25:00', 'device');
INSERT INTO `vital_record_tab` VALUES (17, 1, 'bp_sys', 143.00, 'mmHg', '2026-11-14 08:05:00', 'device');
INSERT INTO `vital_record_tab` VALUES (18, 1, 'bp_dia', 88.00, 'mmHg', '2026-11-14 08:05:00', 'device');
INSERT INTO `vital_record_tab` VALUES (19, 1, 'bp_sys', 142.00, 'mmHg', '2026-11-21 08:15:00', 'device');
INSERT INTO `vital_record_tab` VALUES (20, 1, 'bp_dia', 87.00, 'mmHg', '2026-11-21 08:15:00', 'device');
INSERT INTO `vital_record_tab` VALUES (21, 1, 'bp_sys', 143.00, 'mmHg', '2026-11-26 08:20:00', 'device');
INSERT INTO `vital_record_tab` VALUES (22, 1, 'bp_dia', 88.00, 'mmHg', '2026-11-26 08:20:00', 'device');
INSERT INTO `vital_record_tab` VALUES (23, 1, 'bp_sys', 141.00, 'mmHg', '2026-11-28 08:00:00', 'device');
INSERT INTO `vital_record_tab` VALUES (24, 1, 'bp_dia', 86.00, 'mmHg', '2026-11-28 08:00:00', 'device');
INSERT INTO `vital_record_tab` VALUES (25, 1, 'glucose', 8.90, 'mmol/L', '2026-08-01 07:30:00', 'manual');
INSERT INTO `vital_record_tab` VALUES (26, 1, 'glucose', 8.40, 'mmol/L', '2026-09-01 07:30:00', 'manual');
INSERT INTO `vital_record_tab` VALUES (27, 1, 'glucose', 8.10, 'mmol/L', '2026-10-01 07:30:00', 'manual');
INSERT INTO `vital_record_tab` VALUES (28, 1, 'glucose', 7.80, 'mmol/L', '2026-11-18 07:30:00', 'report');
INSERT INTO `vital_record_tab` VALUES (29, 1, 'hba1c', 8.60, '%', '2026-08-01 09:00:00', 'report');
INSERT INTO `vital_record_tab` VALUES (30, 1, 'hba1c', 8.00, '%', '2026-09-20 09:00:00', 'report');
INSERT INTO `vital_record_tab` VALUES (31, 1, 'hba1c', 7.80, '%', '2026-10-25 09:00:00', 'report');
INSERT INTO `vital_record_tab` VALUES (32, 1, 'hba1c', 7.60, '%', '2026-11-18 09:00:00', 'report');
INSERT INTO `vital_record_tab` VALUES (33, 1, 'ldl', 3.80, 'mmol/L', '2026-08-01 09:00:00', 'report');
INSERT INTO `vital_record_tab` VALUES (34, 1, 'ldl', 3.50, 'mmol/L', '2026-09-20 09:00:00', 'report');
INSERT INTO `vital_record_tab` VALUES (35, 1, 'ldl', 3.30, 'mmol/L', '2026-10-25 09:00:00', 'report');
INSERT INTO `vital_record_tab` VALUES (36, 1, 'ldl', 3.12, 'mmol/L', '2026-11-18 09:00:00', 'report');
INSERT INTO `vital_record_tab` VALUES (37, 1, 'weight', 74.20, 'kg', '2026-08-01 08:00:00', 'device');
INSERT INTO `vital_record_tab` VALUES (38, 1, 'weight', 73.60, 'kg', '2026-09-12 08:00:00', 'device');
INSERT INTO `vital_record_tab` VALUES (39, 1, 'weight', 73.20, 'kg', '2026-10-10 08:00:00', 'device');
INSERT INTO `vital_record_tab` VALUES (40, 1, 'weight', 72.60, 'kg', '2026-11-18 08:00:00', 'device');
INSERT INTO `vital_record_tab` VALUES (41, 1, 'bp_sys', 132.00, 'mmHg', '2026-08-20 08:00:00', 'manual');
INSERT INTO `vital_record_tab` VALUES (42, 1, 'bp_dia', 82.00, 'mmHg', '2026-08-20 08:00:00', 'manual');
INSERT INTO `vital_record_tab` VALUES (43, 1, 'bp_sys', 136.00, 'mmHg', '2026-09-18 08:00:00', 'manual');
INSERT INTO `vital_record_tab` VALUES (44, 1, 'bp_dia', 84.00, 'mmHg', '2026-09-18 08:00:00', 'manual');
INSERT INTO `vital_record_tab` VALUES (45, 1, 'bp_sys', 134.00, 'mmHg', '2026-10-18 08:00:00', 'manual');
INSERT INTO `vital_record_tab` VALUES (46, 1, 'bp_dia', 82.00, 'mmHg', '2026-10-18 08:00:00', 'manual');
INSERT INTO `vital_record_tab` VALUES (47, 1, 'bp_sys', 138.00, 'mmHg', '2026-11-25 08:00:00', 'manual');
INSERT INTO `vital_record_tab` VALUES (48, 1, 'bp_dia', 86.00, 'mmHg', '2026-11-25 08:00:00', 'manual');
INSERT INTO `vital_record_tab` VALUES (49, 2, 'bp_sys', 132.00, 'mmHg', '2026-12-10 08:00:00', 'manual');
INSERT INTO `vital_record_tab` VALUES (50, 2, 'bp_dia', 84.00, 'mmHg', '2026-12-10 08:00:00', 'manual');
INSERT INTO `vital_record_tab` VALUES (51, 1, 'bp_sys', 139.00, 'mmHg', '2026-12-01 08:00:00', 'device');
INSERT INTO `vital_record_tab` VALUES (52, 1, 'bp_dia', 86.00, 'mmHg', '2026-12-01 08:00:00', 'device');
INSERT INTO `vital_record_tab` VALUES (53, 1, 'bp_sys', 137.00, 'mmHg', '2026-12-05 08:10:00', 'device');
INSERT INTO `vital_record_tab` VALUES (54, 1, 'bp_dia', 85.00, 'mmHg', '2026-12-05 08:10:00', 'device');
INSERT INTO `vital_record_tab` VALUES (55, 1, 'bp_sys', 136.00, 'mmHg', '2026-12-09 08:05:00', 'device');
INSERT INTO `vital_record_tab` VALUES (56, 1, 'bp_dia', 84.00, 'mmHg', '2026-12-09 08:05:00', 'device');
INSERT INTO `vital_record_tab` VALUES (57, 1, 'glucose', 8.70, 'mmol/L', '2026-08-14 07:30:00', 'manual');
INSERT INTO `vital_record_tab` VALUES (58, 1, 'glucose', 8.50, 'mmol/L', '2026-08-28 07:30:00', 'manual');
INSERT INTO `vital_record_tab` VALUES (59, 1, 'glucose', 8.20, 'mmol/L', '2026-09-14 07:30:00', 'manual');
INSERT INTO `vital_record_tab` VALUES (60, 1, 'glucose', 8.00, 'mmol/L', '2026-09-28 07:30:00', 'manual');
INSERT INTO `vital_record_tab` VALUES (61, 1, 'glucose', 8.00, 'mmol/L', '2026-10-14 07:30:00', 'manual');
INSERT INTO `vital_record_tab` VALUES (62, 1, 'glucose', 7.90, 'mmol/L', '2026-10-28 07:30:00', 'manual');
INSERT INTO `vital_record_tab` VALUES (63, 1, 'glucose', 7.90, 'mmol/L', '2026-11-04 07:30:00', 'manual');
INSERT INTO `vital_record_tab` VALUES (64, 1, 'glucose', 8.00, 'mmol/L', '2026-11-11 07:30:00', 'manual');
INSERT INTO `vital_record_tab` VALUES (65, 1, 'glucose', 7.60, 'mmol/L', '2026-11-25 07:30:00', 'manual');
INSERT INTO `vital_record_tab` VALUES (66, 1, 'glucose', 7.50, 'mmol/L', '2026-12-02 07:30:00', 'manual');
INSERT INTO `vital_record_tab` VALUES (67, 1, 'glucose', 7.30, 'mmol/L', '2026-12-09 07:30:00', 'manual');
INSERT INTO `vital_record_tab` VALUES (68, 1, 'hba1c', 7.40, '%', '2026-12-05 09:00:00', 'report');
INSERT INTO `vital_record_tab` VALUES (69, 1, 'ldl', 3.05, 'mmol/L', '2026-12-05 09:00:00', 'report');
INSERT INTO `vital_record_tab` VALUES (70, 1, 'weight', 74.00, 'kg', '2026-08-20 08:00:00', 'device');
INSERT INTO `vital_record_tab` VALUES (71, 1, 'weight', 73.40, 'kg', '2026-09-24 08:00:00', 'device');
INSERT INTO `vital_record_tab` VALUES (72, 1, 'weight', 72.90, 'kg', '2026-10-22 08:00:00', 'device');
INSERT INTO `vital_record_tab` VALUES (73, 1, 'weight', 72.40, 'kg', '2026-11-25 08:00:00', 'device');
INSERT INTO `vital_record_tab` VALUES (74, 1, 'weight', 72.20, 'kg', '2026-12-05 08:00:00', 'device');

SET FOREIGN_KEY_CHECKS = 1;
