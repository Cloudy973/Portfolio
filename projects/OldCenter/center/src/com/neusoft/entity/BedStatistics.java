package com.neusoft.entity;

/**
 * 床位状态统计结果（床位示意图数据源）。
 */
public class BedStatistics {

    private int total;          // 总床位数
    private int freeCount;      // 空闲
    private int occupiedCount;  // 有人
    private int outCount;       // 外出

    public BedStatistics() {
    }

    public BedStatistics(int total, int freeCount, int occupiedCount, int outCount) {
        this.total = total;
        this.freeCount = freeCount;
        this.occupiedCount = occupiedCount;
        this.outCount = outCount;
    }

    public int getTotal() {
        return total;
    }

    public void setTotal(int total) {
        this.total = total;
    }

    public int getFreeCount() {
        return freeCount;
    }

    public void setFreeCount(int freeCount) {
        this.freeCount = freeCount;
    }

    public int getOccupiedCount() {
        return occupiedCount;
    }

    public void setOccupiedCount(int occupiedCount) {
        this.occupiedCount = occupiedCount;
    }

    public int getOutCount() {
        return outCount;
    }

    public void setOutCount(int outCount) {
        this.outCount = outCount;
    }

    @Override
    public String toString() {
        return "总床位=" + total + "，空闲=" + freeCount
                + "，有人=" + occupiedCount + "，外出=" + outCount;
    }
}
