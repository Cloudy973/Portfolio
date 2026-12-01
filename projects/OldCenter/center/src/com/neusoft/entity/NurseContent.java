package com.neusoft.entity;

public class NurseContent {
    private Integer id;
    private String serialNumber;    // 编号
    private String nursingName;     // 名称
    private String servicePrice;    // 价格
    private String message;         // 描述
    private Integer status;         // 状态 1: 启用; 2: 停用
    private String executionCycle;  // 执行周期
    private String executionTimes;  // 执行次数
    private Integer isDeleted;      // 逻辑删除

    public NurseContent() {}

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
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

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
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

    public Integer getIsDeleted() {
        return isDeleted;
    }

    public void setIsDeleted(Integer isDeleted) {
        this.isDeleted = isDeleted;
    }

    @Override
    public String toString() {
        return "NurseContent{" + "id=" + id + ", serialNumber='" + serialNumber + '\'' + ", nursingName='" + nursingName + '\'' + ", servicePrice='" + servicePrice + '\'' + ", message='" + message + '\'' + ", status=" + status + ", executionCycle='" + executionCycle + '\'' + ", executionTimes='" + executionTimes + '\'' + ", isDeleted=" + isDeleted + '}';
    }

}