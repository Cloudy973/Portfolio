package com.neusoft.test;

import com.neusoft.dao.ICustomerDao;
import com.neusoft.dao.impl.ICustomerDaoImpl;

public class CustomerTest {
    public static void main(String[] args) {
        ICustomerDao customerDao = new ICustomerDaoImpl();

        // try {
        //     Customer customer = new Customer();
        //     customer.setId(1);
        //
        //     // 设置新的合同到期时间
        //     SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        //     Date newDate = sdf.parse("2027-12-31");
        //     customer.setExpirationDate(newDate);
        //
        //     int updateRows = customerDao.updateCustomer(customer);
        //     System.out.println("修改客户成功，影响客户表行数: " + updateRows);
        // } catch (Exception e) {
        //     System.out.println("修改测试失败: " + e.getMessage());
        //     e.printStackTrace();
        // }


        try {
            int deleteRows = customerDao.deleteCustomer(1);
            System.out.println("删除客户成功，影响客户表行数: " + deleteRows);
        } catch (Exception e) {
            System.out.println("删除测试失败: " + e.getMessage());
            e.printStackTrace();
        }

    }
}