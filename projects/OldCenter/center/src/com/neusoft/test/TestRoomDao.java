package com.neusoft.test;

import com.neusoft.dao.IBedDao;
import com.neusoft.dao.impl.IBedDaoImpl;

import java.util.List;

public class TestRoomDao {

    public static void main(String[] args) {
        IBedDao bedDao = new IBedDaoImpl();
        List<Integer> roomNos = bedDao.getAllRoomNos();
        if (roomNos.isEmpty()) {
            System.out.println("目前没有房间信息");
        } else {
            System.out.println("========== 房间选择 ==========");
            System.out.println("可选房间：");
            for (Integer roomNo : roomNos) {
                System.out.println(roomNo);
            }
        }
    }

}