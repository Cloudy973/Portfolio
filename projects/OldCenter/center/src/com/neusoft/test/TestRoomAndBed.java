package com.neusoft.test;

import com.neusoft.dao.IBedDao;
import com.neusoft.dao.impl.IBedDaoImpl;
import com.neusoft.entity.Bed;

import java.util.List;
import java.util.Scanner;

public class TestRoomAndBed {

    public static void main(String[] args) {
        IBedDao bedDao = new IBedDaoImpl();
        Scanner scanner = new Scanner(System.in);
        List<Integer> roomNos = bedDao.getAllRoomNos();

        if (roomNos.isEmpty()) {
            System.out.println("目前没有房间信息");
            return;
        }
        System.out.println("========== 房间选择 ==========");
        System.out.println("可选房间：");
        for (Integer roomNo : roomNos) {
            System.out.println(roomNo);
        }
        System.out.print("请输入房间号：");
        int roomNo = scanner.nextInt();
        if (!roomNos.contains(roomNo)) {
            System.out.println("房间号不存在，请重新选择");
            return;
        }
        List<Bed> beds = bedDao.getAvailableBeds(roomNo);
        if (beds.isEmpty()) {
            System.out.println(roomNo + " 房间没有空闲床位");
            return;
        }
        System.out.println(roomNo + " 房间的空闲床位：");
        for (Bed bed : beds) {
            System.out.println("床位ID：" + bed.getId() + "，床位编号：" + bed.getBedNo());
        }
        System.out.print("请输入床位编号：");
        String bedNo = scanner.next();
        boolean found = false;
        for (Bed bed : beds) {
            if (bed.getBedNo().equals(bedNo)) {
                found = true;
                break;
            }
        }
        if (found) {
            System.out.println("你选择的床位是：" + bedNo);
        } else {
            System.out.println("床位编号无效，或该床位当前不可选");
        }
        scanner.close();
    }

}