package com.neusoft.entity;

import java.util.Date;

public class Outward {
    private Integer id;                   // 主键
    private String remarks;               // 备注[cite: 2]
    private Integer isDeleted;            // 逻辑删除标记 (0: 显示; 1: 隐藏)[cite: 2]
    private Integer customerId;           // 客户ID[cite: 2]
    private String outgoingreason;        // 外出事由[cite: 2]
    private Date outgoingtime;            // 外出时间[cite: 2]
    private Date expectedreturntime;      // 预计回院时间[cite: 2]
    private Date actualreturntime;        // 实际回院时间[cite: 2]
    private String escorted;              // 陪同人[cite: 2]
    private String relation;              // 与老人关系[cite: 2]
    private String escortedtel;           // 陪同人电话[cite: 2]
    private Integer auditstatus;          // 审批状态：0-已提交，1-同意，2-拒绝[cite: 2]
    private String auditperson;           // 审批人[cite: 2]
    private Date audittime;               // 审批时间[cite: 2]

    // 扩展字段（用于联表查询时展示客户姓名）
    private String customerName;

    public Outward() {}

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

    public String getOutgoingreason() {
        return outgoingreason;
    }

    public void setOutgoingreason(String outgoingreason) {
        this.outgoingreason = outgoingreason;
    }

    public Integer getCustomerId() {
        return customerId;
    }

    public void setCustomerId(Integer customerId) {
        this.customerId = customerId;
    }

    public Date getOutgoingtime() {
        return outgoingtime;
    }

    public void setOutgoingtime(Date outgoingtime) {
        this.outgoingtime = outgoingtime;
    }

    public Date getExpectedreturntime() {
        return expectedreturntime;
    }

    public void setExpectedreturntime(Date expectedreturntime) {
        this.expectedreturntime = expectedreturntime;
    }

    public String getEscorted() {
        return escorted;
    }

    public void setEscorted(String escorted) {
        this.escorted = escorted;
    }

    public Date getActualreturntime() {
        return actualreturntime;
    }

    public void setActualreturntime(Date actualreturntime) {
        this.actualreturntime = actualreturntime;
    }

    public String getRelation() {
        return relation;
    }

    public void setRelation(String relation) {
        this.relation = relation;
    }

    public String getEscortedtel() {
        return escortedtel;
    }

    public void setEscortedtel(String escortedtel) {
        this.escortedtel = escortedtel;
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
        return "Outward{" + "id=" + id + ", remarks='" + remarks + '\'' + ", isDeleted=" + isDeleted + ", customerId=" + customerId + ", outgoingreason='" + outgoingreason + '\'' + ", outgoingtime=" + outgoingtime + ", expectedreturntime=" + expectedreturntime + ", actualreturntime=" + actualreturntime + ", escorted='" + escorted + '\'' + ", relation='" + relation + '\'' + ", escortedtel='" + escortedtel + '\'' + ", auditstatus=" + auditstatus + ", auditperson='" + auditperson + '\'' + ", audittime=" + audittime + ", customerName='" + customerName + '\'' + '}';
    }

}