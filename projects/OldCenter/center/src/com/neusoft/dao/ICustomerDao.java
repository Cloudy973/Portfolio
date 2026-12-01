package com.neusoft.dao;

import com.neusoft.entity.Customer;

import java.util.List;

public interface ICustomerDao {

    int insert(Customer customer);// 新增客户

    int insertAndGetId(Customer customer);// 入住登记

    int deleteCustomer(Integer id);// 逻辑删除客户

    int updateCustomer(Customer customer);// 修改客户信息

    List<Customer> getCustomersByName(String name);// 根据姓名模糊查询客户

    Customer getCustomerById(Integer id);// 根据客户ID查询客户

    List<Customer> getAllCustomers();// 查询全部未删除客户

    // 组合查询客户列表
    // 客户姓名（模糊）
    // 老人类型 1-自理老人（无护理级别） 2-护理老人（有护理级别）
    // 健康管家ID
    List<Customer> queryCustomers(String name, Integer elderType, Integer stewardId);

    // 设置服务对象
    int bindSteward(Integer customerId, Integer stewardId);

    // 查询尚未分配健康管家的客户
    List<Customer> getCustomersWithoutSteward(String name);

    // 查询指定健康管家服务的客户列表。
    List<Customer> getCustomersBySteward(Integer stewardId, String name);

    // 更新客户的护理级别
    int updateLevelId(Integer customerId, Integer levelId);

}