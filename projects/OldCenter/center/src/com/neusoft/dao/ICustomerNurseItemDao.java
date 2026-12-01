package com.neusoft.dao;

import com.neusoft.entity.CustomerNurseItem;

import java.util.List;

public interface ICustomerNurseItemDao {
    // 查询客户已购买的护理项目列表（服务关注数据源）。0-生效 1-已移除；为 null 表示只查生效
    List<CustomerNurseItem> queryByCustomer(Integer customerId, String itemName, Integer isDeleted);

    // 按ID查询
    CustomerNurseItem getById(Integer id);

    // 查询客户在指定护理级别下已配置的所有项目
    List<CustomerNurseItem> getByCustomerAndLevel(Integer customerId, Integer levelId);

    // 判断客户是否已拥有某个生效的护理项目
    boolean hasItem(Integer customerId, Integer itemId);

    // 批量新增客户护理项目
    int batchInsert(List<CustomerNurseItem> items);

    // 单个新增客户护理项目
    int insert(CustomerNurseItem item);
    // 续费：总数量 = 原有数量 + 新增数量，同时更新服务到期时间。

    int renew(Integer id, Integer addNumber, java.util.Date maturityTime);

    // 逻辑删除客户护理项目的某一条
    int logicalDelete(Integer id);

    // 逻辑删除客户在指定级别下的全部护理项目
    int logicalDeleteByCustomerAndLevel(Integer customerId, Integer levelId);

}