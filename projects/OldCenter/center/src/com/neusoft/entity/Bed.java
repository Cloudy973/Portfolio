package com.neusoft.entity;

/**
 * 床位实体，对应 bed 表。
 */
public class Bed {

    private Integer id;
    private Integer roomNo;      // 房间编号
    private Integer bedStatus;   // 房间状态 1：空闲 2：有人 3：外出
    private String remarks;      // 备注
    private String bedNo;        // 床位编号

    /** 扩展字段：所属楼层（联 room 表，非 bed 表字段） */
    private String roomFloor;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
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

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }

    public String getBedNo() {
        return bedNo;
    }

    public void setBedNo(String bedNo) {
        this.bedNo = bedNo;
    }

    public String getRoomFloor() {
        return roomFloor;
    }

    public void setRoomFloor(String roomFloor) {
        this.roomFloor = roomFloor;
    }

    /**
     * 床位状态的中文描述，便于控制台直接展示。
     */
    public String getBedStatusText() {
        if (bedStatus == null) {
            return "未知";
        }
        switch (bedStatus) {
            case 1:
                return "空闲";
            case 2:
                return "有人";
            case 3:
                return "外出";
            default:
                return "非法状态(" + bedStatus + ")";
        }
    }

    @Override
    public String toString() {
        return "床位[ID=" + id + "，编号=" + bedNo
                + "，房间=" + roomNo
                + (roomFloor == null ? "" : "，楼层=" + roomFloor)
                + "，状态=" + getBedStatusText() + "]";
    }
}
