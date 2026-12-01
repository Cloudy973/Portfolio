package com.neusoft.dao;

import com.neusoft.entity.Bed;
import com.neusoft.entity.BedDetails;
import com.neusoft.entity.BedStatistics;
import com.neusoft.entity.Room;

import java.util.Date;
import java.util.List;

public interface IBedDao {

    // 房间
    List<Integer> getAllRoomNos();// 查询所有房间号

    List<String> getAllFloors();// 查询全部楼层

    List<Room> getRoomsByFloor(String floor);// 按楼层查询房间列表

    Room getRoomByNo(Integer roomNo);// 按房间号查询房间

    // 床位
    List<Bed> getAvailableBeds(Integer roomNo);// 按房间号查询空闲床位

    List<Bed> getBedsByRoom(Integer roomNo);// 按房间号查询全部床位

    Bed getBedById(Integer id);// 按ID查询床位

    BedStatistics getBedStatistics();// 床位示意图

    // 床位使用详情
    // 查询床位使用详情列表。
    // 使用状态 0 正在使用 1 使用历史
    List<BedDetails> queryBedDetails(String customerName, Date checkinDate, Integer isDeleted);

    BedDetails getActiveBedDetailsByCustomer(Integer customerId);// 查询某客户当前生效的床位使用详情

    int updateBedDetailsEndDate(Integer bedDetailsId, Date endDate);// 修改床位使用详情的结束时间

    // 床位调换
    /*
    只能是当天调换当天办理
    1.只能调换到空闲的床位
    2.删除客户旧床位详情信息(更改为失效)床位使用结束时间为当前日期
    3.添加新床位记录的记录，入住时间为当前日期
    4.修改旧床位的状态为空闲，修改新床位的状态为有人
    5.修改客户信息包括：新房间号、 新床位号、楼号
    6.房间号：获取所有楼层的房间号，下拉列表分组选择
    7.床位号：根据选择的房间号联动获取房间内的空闲床位
     */
    int exchangeBed(Integer customerId, Integer newBedId);

}