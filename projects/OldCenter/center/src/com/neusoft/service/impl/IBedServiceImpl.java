package com.neusoft.service.impl;

import com.neusoft.common.Common;
import com.neusoft.dao.IBedDao;
import com.neusoft.dao.ICustomerDao;
import com.neusoft.dao.impl.IBedDaoImpl;
import com.neusoft.dao.impl.ICustomerDaoImpl;
import com.neusoft.entity.Bed;
import com.neusoft.entity.BedDetails;
import com.neusoft.entity.BedStatistics;
import com.neusoft.entity.Room;
import com.neusoft.service.IBedService;

import java.util.Date;
import java.util.List;

public class IBedServiceImpl implements IBedService {

    private final IBedDao bedDao = new IBedDaoImpl();
    private final ICustomerDao customerDao = new ICustomerDaoImpl();

    @Override
    public List<String> getAllFloors() {
        return bedDao.getAllFloors();
    }

    @Override
    public List<Room> getRoomsByFloor(String floor) {
        return bedDao.getRoomsByFloor(floor);
    }

    @Override
    public List<Integer> getAllRoomNos() {
        return bedDao.getAllRoomNos();
    }

    @Override
    public List<Bed> getAvailableBeds(Integer roomNo) {
        return bedDao.getAvailableBeds(roomNo);
    }

    @Override
    public List<Bed> getBedsByRoom(Integer roomNo) {
        return bedDao.getBedsByRoom(roomNo);
    }

    @Override
    public BedStatistics getBedStatistics() {
        return bedDao.getBedStatistics();
    }

    @Override
    public List<BedDetails> queryBedDetails(String customerName, Date checkinDate, Integer isDeleted) {
        Integer state = (isDeleted == null) ? Common.SHOWN : isDeleted;
        return bedDao.queryBedDetails(customerName, checkinDate, state);
    }

    @Override
    public int updateBedDetailsEndDate(Integer bedDetailsId, Date endDate) {
        return bedDao.updateBedDetailsEndDate(bedDetailsId, endDate);
    }

    @Override
    public int exchangeBed(Integer customerId, Integer newBedId) {
        return bedDao.exchangeBed(customerId, newBedId);
    }
}