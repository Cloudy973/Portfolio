package com.neusoft.common;

public interface Common {

    // 数据库连接
    String DB_USER = "root";
    String DB_PASSWORD = "密码";
    String DB_URL = "jdbc:mysql://localhost:3306/center";
    String FIXED_BUILDING_NO = "606"; // 楼栋固定606

    // 逻辑删除标记
    // 0：显示 1：隐藏

    Integer SHOWN = 0;// 显示
    Integer HIDDEN = 1;// 隐藏
    @Deprecated
    Integer CUSTOMER_HIDDEN = 1;

    // 床位状态
    // 1 空闲 2 有人 3 外出
    Integer BED_STATUS_FREE = 1;// 床位空闲
    Integer BED_STATUS_OCCUPIED = 2;// 床位有人
    Integer BED_STATUS_OUT = 3;// 床位外出

    // 性别
    // customer:0 男、1 女
    // user:0 女、1 男
    // customer表
    Integer CUSTOMER_SEX_MALE = 0;// 客户性别：男
    Integer CUSTOMER_SEX_FEMALE = 1;// 客户性别：女

    // user表
    Integer USER_SEX_FEMALE = 0;// 用户性别：女
    Integer USER_SEX_MALE = 1;// 用户性别：男

    // 审批状态
    // 0 已提交 1 同意 2 拒绝
    Integer AUDIT_SUBMITTED = 0;// 审批状态：已提交待审批
    Integer AUDIT_AGREE = 1;// 审批状态：同意
    Integer AUDIT_REFUSE = 2;// 审批状态：拒绝

    // 退住类型
    // 0 正常退住 1 死亡退住 2 保留床位
    Integer RETREAT_TYPE_NORMAL = 0;// 退住类型：正常退住
    Integer RETREAT_TYPE_DEATH = 1;// 退住类型：死亡退住
    Integer RETREAT_TYPE_KEEP_BED = 2;// 退住类型：保留床位

    // 启用状态
    // 1 启用 2 停用
    Integer STATUS_ENABLED = 1;// 启用
    Integer STATUS_DISABLED = 2;// 停用

    // 系统角色编号
    Integer ROLE_ADMIN = 1;// 系统管理员
    Integer ROLE_STEWARD = 2;// 健康管家

    // 客户护理项目状态
    Integer NURSE_ITEM_NORMAL = 1;// 数量正常
    Integer NURSE_ITEM_OWED = 2;// 数量欠费
    Integer NURSE_ITEM_EXPIRED = 3;// 已到期
    Integer NURSE_ITEM_NOT_EXPIRED = 4;// 未到期

    // 客户类型
    Integer CUSTOMER_TYPE_SELF_CARE = 1; // 自理老人
    Integer CUSTOMER_TYPE_NURSING = 2;// 护理老人

    // 客户护理项目默认部分
    // 购买服务默认数量
    Integer DEFAULT_BUY_NUMBER = 1;
    // 购买服务默认到期月数
    int DEFAULT_MATURITY_MONTHS = 3;

}