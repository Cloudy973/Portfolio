package com.neusoft.entity;

import java.util.Date;

public class Backdown {
    private Integer id;             // 主键[cite: 1]
    private String remarks;         // 备注[cite: 1]
    private Integer isDeleted;      // 逻辑删除标记 (0: 显示; 1: 隐藏)[cite: 1]
    private Integer customerId;     // 客户ID[cite: 1]
    private Date retreattime;       // 退住时间[cite: 1]
    private Integer retreattype;    // 退住类型：0-正常退住，1-死亡退住，2-保留床位[cite: 1]
    private String retreatreason;   // 退住原因[cite: 1]
    private Integer auditstatus;    // 审批状态：0-已提交，1-同意，2-拒绝[cite: 1]
    private String auditperson;     // 审批人[cite: 1]
    private Date audittime;         // 审批时间[cite: 1]

    // 扩展字段（非数据库物理字段，用于在联表查询时方便前端展示客户姓名）
    private String customerName;

    // 无参构造函数
    public Backdown() {
    }

    // 全参构造函数
    public Backdown(Integer id, String remarks, Integer isDeleted, Integer customerId, Date retreattime, Integer retreattype, String retreatreason, Integer auditstatus, String auditperson, Date audittime) {
        this.id = id;
        this.remarks = remarks;
        this.isDeleted = isDeleted;
        this.customerId = customerId;
        this.retreattime = retreattime;
        this.retreattype = retreattype;
        this.retreatreason = retreatreason;
        this.auditstatus = auditstatus;
        this.auditperson = auditperson;
        this.audittime = audittime;
    }

    // Getters 和 Setters 方法
    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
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

    public Date getRetreattime() {
        return retreattime;
    }

    public void setRetreattime(Date retreattime) {
        this.retreattime = retreattime;
    }

    public Integer getRetreattype() {
        return retreattype;
    }

    public void setRetreattype(Integer retreattype) {
        this.retreattype = retreattype;
    }

    public String getRetreatreason() {
        return retreatreason;
    }

    public void setRetreatreason(String retreatreason) {
        this.retreatreason = retreatreason;
    }

    public Integer getAuditstatus() {
        return auditstatus;
    }

    public void setAuditstatus(Integer auditstatus) {
        this.auditstatus = auditstatus;
    }

    public String getAuditperson() {
        return auditperson;
    }

    public void setAuditperson(String auditperson) {
        this.auditperson = auditperson;
    }

    public Date getAudittime() {
        return audittime;
    }

    public void setAudittime(Date audittime) {
        this.audittime = audittime;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    @Override
    public String toString() {
        return "Backdown{" +
                "id=" + id +
                ", remarks='" + remarks + '\'' +
                ", isDeleted=" + isDeleted +
                ", customerId=" + customerId +
                ", retreattime=" + retreattime +
                ", retreattype=" + retreattype +
                ", retreatreason='" + retreatreason + '\'' +
                ", auditstatus=" + auditstatus +
                ", auditperson='" + auditperson + '\'' +
                ", audittime=" + audittime +
                ", customerName='" + customerName + '\'' +
                '}';
    }
}