package com.neusoft.service;

import com.neusoft.entity.Backdown;
import com.neusoft.entity.Customer;
import com.neusoft.entity.CustomerNurseItem;
import com.neusoft.entity.NurseRecord;
import com.neusoft.entity.Outward;
import com.neusoft.entity.User;

import java.util.Date;
import java.util.List;

public interface IStewardService {

    List<User> queryStewards(String name); // 查健康管家

    List<Customer> getCustomersWithoutSteward(String name); // 查没分配管家的客户

    List<Customer> getServedCustomers(Integer stewardId, String name); // 查管家服务的客户

    void assignCustomer(Integer stewardId, Integer customerId); // 给管家分配客户

    void removeCustomer(Integer stewardId, Integer customerId); // 移除管家服务的客户

    List<CustomerNurseItem> queryFollowItems(Integer customerId, String itemName); // 查客户买的护理项目

    int renewItem(Integer id, Integer addNumber, Date maturityTime); // 续费

    int removeItem(Integer id); // 移除项目

    int buyItem(Integer customerId, Integer itemId, Integer number, Date maturityTime); // 购买项目

    int doDailyCare(NurseRecord record); // 日常护理，生成记录

    List<NurseRecord> queryRecords(Integer customerId, String customerName); // 查护理记录

    int deleteRecord(Integer id); // 删护理记录

    int submitOutward(Outward outward, Integer stewardId); // 提交外出申请

    List<Outward> queryOutwards(Integer stewardId, String customerName); // 查外出申请

    void registerReturn(Integer outwardId, Date actualReturnTime); // 登记回院时间

    int submitBackdown(Backdown backdown, Integer stewardId); // 提交退住申请

    List<Backdown> queryBackdowns(Integer stewardId, String customerName); // 查退住申请
}
