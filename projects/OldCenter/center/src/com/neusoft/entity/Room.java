package com.neusoft.entity;

/**
 * 房间实体，对应 room 表。
 */
public class Room {

    private Integer id;
    private String roomFloor;   // 房间楼层
    private Integer roomNo;     // 房间编号

    /** 扩展字段：该房间床位数（统计用，非 room 表字段） */
    private Integer bedTotal;
    /** 扩展字段：该房间空闲床位数 */
    private Integer freeCount;
    /** 扩展字段：该房间有人床位数 */
    private Integer occupiedCount;
    /** 扩展字段：该房间外出床位数 */
    private Integer outCount;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getRoomFloor() {
        return roomFloor;
    }

    public void setRoomFloor(String roomFloor) {
        this.roomFloor = roomFloor;
    }

    public Integer getRoomNo() {
        return roomNo;
    }

    public void setRoomNo(Integer roomNo) {
        this.roomNo = roomNo;
    }

    public Integer getBedTotal() {
        return bedTotal;
    }

    public void setBedTotal(Integer bedTotal) {
        this.bedTotal = bedTotal;
    }

    public Integer getFreeCount() {
        return freeCount;
    }

    public void setFreeCount(Integer freeCount) {
        this.freeCount = freeCount;
    }

    public Integer getOccupiedCount() {
        return occupiedCount;
    }

    public void setOccupiedCount(Integer occupiedCount) {
        this.occupiedCount = occupiedCount;
    }

    public Integer getOutCount() {
        return outCount;
    }

    public void setOutCount(Integer outCount) {
        this.outCount = outCount;
    }

    @Override
    public String toString() {
        return "Room{id=" + id + ", floor='" + roomFloor + "', roomNo=" + roomNo + '}';
    }
}
