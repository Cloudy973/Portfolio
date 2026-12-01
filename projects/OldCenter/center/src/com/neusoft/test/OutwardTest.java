package com.neusoft.test;

import com.neusoft.dao.IOutwardDao;
import com.neusoft.dao.impl.IOutwardDaoImpl;
import com.neusoft.entity.Outward;

import java.util.List;

public class OutwardTest {
    public static void main(String[] args) {
        IOutwardDao outwardDao = new IOutwardDaoImpl();

        try {
            System.out.println("浏览所有外出登记");
            List<Outward> list = outwardDao.getAllOutwards();
            for (Outward o : list) {
                System.out.println("外出ID: " + o.getId() + ", 客户姓名: " + o.getCustomerName() + ", 事由: " + o.getOutgoingreason());
            }
            System.out.println("\n按客户姓名模糊查询 ('张')");
            List<Outward> searchList = outwardDao.getOutwardsByCustomerName("张");
            for (Outward o : searchList) {
                System.out.println("命中 - 外出ID: " + o.getId() + ", 客户: " + o.getCustomerName());
            }
            System.out.println("\n审核外出申请");
            int rows = outwardDao.auditOutward(1, 1, "管理员A");
            System.out.println("审核影响行数: " + rows);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}