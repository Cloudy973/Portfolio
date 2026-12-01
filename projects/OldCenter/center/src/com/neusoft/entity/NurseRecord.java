package com.neusoft.entity;

import java.util.Date;

/**
 * 护理记录实体，对应 nurserecord 表。
 */
public class NurseRecord {

    private Integer id;
    private Integer isDeleted;      // 逻辑删除标记（0：显示；1：隐藏）
    private Integer customerId;     // 客户ID
    private Integer itemId;         // 护理项目ID
    private Date nursingTime;       // 护理时间
    private String nursingContent;  // 护理内容（库列名 nursing_content）
    private Integer nursingCount;   // 护理数量
    private Integer userId;         // 护理人员ID

    // ------------------------------------------------------------ 联表扩展字段
    /** 客户姓名 */
    private String customerName;
    /** 护理项目名称 */
    private String nursingName;
    /** 护理项目编号 */
    private String serialNumber;
    /** 护理人员姓名（健康管家） */
    private String userName;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getIsDeleted() {
        return isDeleted;
    }

    public void setIsDeleted(Integer isDeleted) {
        this.isDeleted = isDeleted;
    }

    public Integer getCustomerId() {
        return customerId;
    }

    public void setCustomerId(Integer customerId) {
        this.customerId = customerId;
    }

    public Integer getItemId() {
        return itemId;
    }

    public void setItemId(Integer itemId) {
        this.itemId = itemId;
    }

    public Date getNursingTime() {
        return nursingTime;
    }

    public void setNursingTime(Date nursingTime) {
        this.nursingTime = nursingTime;
    }

    public String getNursingContent() {
        return nursingContent;
    }

    public void setNursingContent(String nursingContent) {
        this.nursingContent = nursingContent;
    }

    public Integer getNursingCount() {
        return nursingCount;
    }

    public void setNursingCount(Integer nursingCount) {
        this.nursingCount = nursingCount;
    }

    public Integer getUserId() {
        return userId;
    }

    public void setUserId(Integer userId) {
        this.userId = userId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public String getNursingName() {
        return nursingName;
    }

    public void setNursingName(String nursingName) {
        this.nursingName = nursingName;
    }

    public String getSerialNumber() {
        return serialNumber;
    }

    public void setSerialNumber(String serialNumber) {
        this.serialNumber = serialNumber;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    @Override
    public String toString() {
        return "护理记录{id=" + id
                + ", 客户=" + customerName
                + ", 项目=" + nursingName
                + ", 护理时间=" + nursingTime
                + ", 数量=" + nursingCount
                + ", 护理人员=" + userName
                + ", 内容=" + (nursingContent == null ? "-" : nursingContent)
                + '}';
    }
}
