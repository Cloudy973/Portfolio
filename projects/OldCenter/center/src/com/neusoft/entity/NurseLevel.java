package com.neusoft.entity;

public class NurseLevel {
    private Integer id;
    private String levelName;     // 护理级别名称[cite: 7]
    private Integer levelStatus;  // 级别状态 1: 启用; 2: 停用[cite: 7]
    private Integer isDeleted;    // 0: 显示; 1: 隐藏[cite: 7]

    public NurseLevel() {}

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getLevelName() {
        return levelName;
    }

    public void setLevelName(String levelName) {
        this.levelName = levelName;
    }

    public Integer getLevelStatus() {
        return levelStatus;
    }

    public void setLevelStatus(Integer levelStatus) {
        this.levelStatus = levelStatus;
    }

    public Integer getIsDeleted() {
        return isDeleted;
    }

    public void setIsDeleted(Integer isDeleted) {
        this.isDeleted = isDeleted;
    }

    @Override
    public String toString() {
        return "NurseLevel{" + "id=" + id + ", levelName='" + levelName + '\'' + ", levelStatus=" + levelStatus + ", isDeleted=" + isDeleted + '}';
    }

}