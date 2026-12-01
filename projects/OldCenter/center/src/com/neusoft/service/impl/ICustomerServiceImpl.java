package com.neusoft.service.impl;

import com.neusoft.dao.ICustomerDao;
import com.neusoft.dao.impl.ICustomerDaoImpl;
import com.neusoft.entity.Customer;
import com.neusoft.service.ICustomerService;

public class ICustomerServiceImpl implements ICustomerService {

    private ICustomerDao customerDao = new ICustomerDaoImpl();

    // 入住登记
    @Override
    public int checkIn(Customer customer) {
        if (customer == null) {
            return -1;
        }
        if (customer.getBirthday() == null
                || customer.getCheckinDate() == null
                || customer.getExpirationDate() == null) {
            return -1;
        }
        // 到期时间不能比入住时间早
        if (customer.getExpirationDate().before(customer.getCheckinDate())) {
            return -4;
        }

        java.util.Date birthday = customer.getBirthday();
        java.util.Date today = new java.util.Date();

        // 生日不能是未来，也不能比入住时间晚
        if (birthday.after(today)) {
            return -1;
        }
        if (customer.getBirthday().after(customer.getCheckinDate())) {
            return -1;
        }

        // 算年龄
        int age = today.getYear() - birthday.getYear();
        if (today.getMonth() < birthday.getMonth()
                || (today.getMonth() == birthday.getMonth()
                && today.getDate() < birthday.getDate())) {
            age = age - 1;
        }
        customer.setCustomerAge(age);

        customer.setCreateTime(new java.util.Date());
        return customerDao.insert(customer);
    }

    // 删除客户
    @Override
    public int deleteCustomer(Integer id) {
        if (id == null || id <= 0) {
            return -1;
        }
        return customerDao.deleteCustomer(id);
    }

    // 修改客户
    @Override
    public int updateCustomer(Customer customer) {
        if (customer == null || customer.getId() == null) {
            return -1;
        }
        return customerDao.updateCustomer(customer);
    }

}
