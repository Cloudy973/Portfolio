package com.neusoft.service;

import com.neusoft.entity.Bed;
import com.neusoft.entity.BedDetails;
import com.neusoft.entity.BedStatistics;
import com.neusoft.entity.Room;

import java.util.Date;
import java.util.List;

public interface IBedService {

    List<String> getAllFloors(); // 查所有楼层

    List<Room> getRoomsByFloor(String floor); // 按楼层查房间

    List<Integer> getAllRoomNos(); // 查所有房间号

    List<Bed> getAvailableBeds(Integer roomNo); // 查某个房间的空床位

    List<Bed> getBedsByRoom(Integer roomNo); // 查某个房间的全部床位

    BedStatistics getBedStatistics(); // 统计床位情况

    List<BedDetails> queryBedDetails(String customerName, Date checkinDate, Integer isDeleted); // 查床位使用详情

    int updateBedDetailsEndDate(Integer bedDetailsId, Date endDate); // 改床位的结束时间

    int exchangeBed(Integer customerId, Integer newBedId); // 床位调换
}
