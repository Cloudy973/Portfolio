
package com.neusoft.test;

import com.neusoft.dao.IBedDao;
import com.neusoft.dao.impl.IBedDaoImpl;
import com.neusoft.entity.Bed;

import java.util.List;

public class TestBedDao {

    public static void main(String[] args) {

        // 创建床位 DAO 对象
        IBedDao bedDao = new IBedDaoImpl();

        // 查询 101 房间的空闲床位
        List<Bed> beds = bedDao.getAvailableBeds(101);

        // 输出查询结果
        if (beds.isEmpty()) {
            System.out.println("101 房间没有空闲床位");
        } else {
            System.out.println("101 房间的空闲床位：");

            for (Bed bed : beds) {
                System.out.println(
                        "床位ID：" + bed.getId()
                                + "，房间号：" + bed.getRoomNo()
                                + "，床位编号：" + bed.getBedNo()
                                + "，床位状态：" + bed.getBedStatus()
                );
            }
        }
    }
}