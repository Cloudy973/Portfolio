package com.neusoft.service;

import com.neusoft.entity.Customer;

public interface ICustomerService {

    int checkIn(Customer customer);// 入住登记

    int deleteCustomer(Integer id);// 删除客户


    int updateCustomer(Customer customer);// 修改客户

}