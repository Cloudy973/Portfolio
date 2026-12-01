package com.neusoft.test;

import com.neusoft.dao.IBackdownDao;
import com.neusoft.dao.impl.IBackdownDaoImpl;
import com.neusoft.entity.Backdown;

import java.util.List;

public class BackdownTest {
    public static void main(String[] args) {
        IBackdownDao backdownDao = new IBackdownDaoImpl();

        try {
            System.out.println("测试浏览所有退住登记信息");
            List<Backdown> allList = backdownDao.getAllBackdowns();
            for (Backdown b : allList) {
                System.out.println("退住ID: " + b.getId() + ", 客户ID: " + b.getCustomerId() + ", 审批状态(0-已提交): " + b.getAuditstatus());
            }

            System.out.println("\n测试按客户名字模糊查询 ('张')");
            List<Backdown> nameList = backdownDao.getBackdownsByCustomerName("张");
            for (Backdown b : nameList) {
                System.out.println("模糊查询命中 - 退住ID: " + b.getId() + ", 客户ID: " + b.getCustomerId());
            }

            System.out.println("\n测试审核退住申请（ID=1，审核通过）");
            int rows = backdownDao.auditBackdown(1, 1, "系统管理员");
            System.out.println("审核操作影响行数: " + rows);

        } catch (Exception e) {
            System.out.println("测试过程中发生异常: " + e.getMessage());
            e.printStackTrace();
        }
    }
}