package com.neusoft.entity;

import com.neusoft.common.Common;

import java.util.Date;

/**
 * 客户护理项目实体，对应 customernurseitem 表。
 *
 * <p>即「服务关注」中客户已购买的护理服务条目。
 * 注意：库中客户字段拼写为 {@code custormer_id}（文档笔误沿用），
 * 实体统一用正确的 {@code customerId} 命名，由 DAO 负责列名映射。</p>
 */
public class CustomerNurseItem {

    private Integer id;
    private Integer itemId;         // 护理项目编号
    private Integer customerId;     // 客户编号（库列名 custormer_id）
    private Integer levelId;        // 护理级别编号
    private Integer nurseNumber;    // 购买数量（剩余可用数量）
    private Integer isDeleted;      // 逻辑删除标记（0：显示；1：隐藏）
    private Date buyTime;           // 服务购买日期
    private Date maturityTime;      // 服务到期日

    // ------------------------------------------------------------ 联表扩展字段
    /** 护理项目编号（nursecontent.serial_number） */
    private String serialNumber;
    /** 护理项目名称 */
    private String nursingName;
    /** 护理项目单价 */
    private String servicePrice;
    /** 护理项目执行周期 */
    private String executionCycle;
    /** 护理项目执行次数 */
    private String executionTimes;
    /** 护理项目当前状态 1 启用 2 停用 */
    private Integer itemStatus;
    /** 客户姓名 */
    private String customerName;

    /**
     * 计算服务状态（需求：到期、欠费、数量正常、未到期）。
     *
     * <p>判定优先级：数量归零 → 欠费；已过到期日 → 到期；
     * 尚未到到期日 → 未到期；其余为数量正常。</p>
     *
     * @return {@link Common#NURSE_ITEM_OWED} 等状态码
     */
    public Integer getServiceStatus() {
        if (nurseNumber == null || nurseNumber <= 0) {
            return Common.NURSE_ITEM_OWED;
        }
        if (maturityTime != null) {
            Date today = new Date();
            boolean earlierYear = maturityTime.getYear() < today.getYear();
            boolean sameYearEarlierMonth = maturityTime.getYear() == today.getYear()
                    && maturityTime.getMonth() < today.getMonth();
            boolean sameMonthEarlierDay = maturityTime.getYear() == today.getYear()
                    && maturityTime.getMonth() == today.getMonth()
                    && maturityTime.getDate() < today.getDate();
            if (earlierYear || sameYearEarlierMonth || sameMonthEarlierDay) {
                return Common.NURSE_ITEM_EXPIRED;
            }
            return Common.NURSE_ITEM_NOT_EXPIRED;
        }
        return Common.NURSE_ITEM_NORMAL;
    }

    /** 服务状态中文描述 */
    public String getServiceStatusText() {
        Integer s = getServiceStatus();
        if (Common.NURSE_ITEM_OWED.equals(s)) {
            return "欠费";
        }
        if (Common.NURSE_ITEM_EXPIRED.equals(s)) {
            return "已到期";
        }
        if (Common.NURSE_ITEM_NOT_EXPIRED.equals(s)) {
            return "未到期";
        }
        return "数量正常";
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getItemId() {
        return itemId;
    }

    public void setItemId(Integer itemId) {
        this.itemId = itemId;
    }

    public Integer getCustomerId() {
        return customerId;
    }

    public void setCustomerId(Integer customerId) {
        this.customerId = customerId;
    }

    public Integer getLevelId() {
        return levelId;
    }

    public void setLevelId(Integer levelId) {
        this.levelId = levelId;
    }

    public Integer getNurseNumber() {
        return nurseNumber;
    }

    public void setNurseNumber(Integer nurseNumber) {
        this.nurseNumber = nurseNumber;
    }

    public Integer getIsDeleted() {
        return isDeleted;
    }

    public void setIsDeleted(Integer isDeleted) {
        this.isDeleted = isDeleted;
    }

    public Date getBuyTime() {
        return buyTime;
    }

    public void setBuyTime(Date buyTime) {
        this.buyTime = buyTime;
    }

    public Date getMaturityTime() {
        return maturityTime;
    }

    public void setMaturityTime(Date maturityTime) {
        this.maturityTime = maturityTime;
    }

    public String getSerialNumber() {
        return serialNumber;
    }

    public void setSerialNumber(String serialNumber) {
        this.serialNumber = serialNumber;
    }

    public String getNursingName() {
        return nursingName;
    }

    public void setNursingName(String nursingName) {
        this.nursingName = nursingName;
    }

    public String getServicePrice() {
        return servicePrice;
    }

    public void setServicePrice(String servicePrice) {
        this.servicePrice = servicePrice;
    }

    public String getExecutionCycle() {
        return executionCycle;
    }

    public void setExecutionCycle(String executionCycle) {
        this.executionCycle = executionCycle;
    }

    public String getExecutionTimes() {
        return executionTimes;
    }

    public void setExecutionTimes(String executionTimes) {
        this.executionTimes = executionTimes;
    }

    public Integer getItemStatus() {
        return itemStatus;
    }

    public void setItemStatus(Integer itemStatus) {
        this.itemStatus = itemStatus;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    @Override
    public String toString() {
        return "客户护理项目{id=" + id
                + ", 客户=" + customerName
                + ", 项目=" + nursingName + "(" + serialNumber + ")"
                + ", 剩余数量=" + nurseNumber
                + ", 购买=" + buyTime
                + ", 到期=" + maturityTime
                + ", 状态=" + getServiceStatusText()
                + '}';
    }
}
