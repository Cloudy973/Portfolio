package com.neusoft.entity;

import java.util.Date;

/**
 * 床位使用详情实体，对应 beddetails 表。
 *
 * <p>一个客户可能有多条床位使用记录，但只有一条是生效的
 * （{@code isDeleted = 0}，即"正在使用"，其余为"使用历史"）。</p>
 */
public class BedDetails {

    private Integer id;
    private Date startDate;       // 床位起始日期
    private Date endDate;         // 床位结束日期
    private String bedDetails;    // 床位详情信息
    private Integer customerId;   // 顾客ID
    private Integer bedId;        // 床位ID
    private Integer isDeleted;    // 逻辑删除标记（0：显示；1：隐藏）

    // ------------------------------------------------------------ 联表扩展字段
    /** 客户姓名（联 customer 表） */
    private String customerName;
    /** 床位编号（联 bed 表） */
    private String bedNo;
    /** 房间号（联 bed 表） */
    private Integer roomNo;
    /** 床位当前状态（联 bed 表）：1 空闲 2 有人 3 外出 */
    private Integer bedStatus;

    /**
     * 使用状态展示值：true 表示"正在使用"，false 表示"使用历史"。
     * 由 {@code isDeleted} 推导，非库字段。
     */
    public String getUsageStateText() {
        return (isDeleted != null && isDeleted == 0) ? "正在使用" : "使用历史";
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Date getStartDate() {
        return startDate;
    }

    public void setStartDate(Date startDate) {
        this.startDate = startDate;
    }

    public Date getEndDate() {
        return endDate;
    }

    public void setEndDate(Date endDate) {
        this.endDate = endDate;
    }

    public String getBedDetails() {
        return bedDetails;
    }

    public void setBedDetails(String bedDetails) {
        this.bedDetails = bedDetails;
    }

    public Integer getCustomerId() {
        return customerId;
    }

    public void setCustomerId(Integer customerId) {
        this.customerId = customerId;
    }

    public Integer getBedId() {
        return bedId;
    }

    public void setBedId(Integer bedId) {
        this.bedId = bedId;
    }

    public Integer getIsDeleted() {
        return isDeleted;
    }

    public void setIsDeleted(Integer isDeleted) {
        this.isDeleted = isDeleted;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public String getBedNo() {
        return bedNo;
    }

    public void setBedNo(String bedNo) {
        this.bedNo = bedNo;
    }

    public Integer getRoomNo() {
        return roomNo;
    }

    public void setRoomNo(Integer roomNo) {
        this.roomNo = roomNo;
    }

    public Integer getBedStatus() {
        return bedStatus;
    }

    public void setBedStatus(Integer bedStatus) {
        this.bedStatus = bedStatus;
    }

    @Override
    public String toString() {
        return "BedDetails{id=" + id
                + ", customerId=" + customerId
                + ", customerName='" + customerName + '\''
                + ", bedId=" + bedId
                + ", bedNo='" + bedNo + '\''
                + ", roomNo=" + roomNo
                + ", startDate=" + startDate
                + ", endDate=" + endDate
                + ", " + getUsageStateText()
                + '}';
    }
}
