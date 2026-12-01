package com.neusoft.controller;

import com.neusoft.entity.Customer;
import com.neusoft.service.ICustomerService;
import com.neusoft.service.impl.ICustomerServiceImpl;

public class CustomerController {

    ICustomerService customerService = new ICustomerServiceImpl();

    public int checkIn(Customer customer) {
        return customerService.checkIn(customer);
    }

}