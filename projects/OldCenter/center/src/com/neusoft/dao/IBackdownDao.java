package com.neusoft.dao;

import com.neusoft.entity.Backdown;

import java.util.List;

public interface IBackdownDao {

    List<Backdown> getAllBackdowns();// 管理员浏览所有退住登记信息列表

    List<Backdown> getBackdownsByCustomerName(String customerName);// 根据客户名字(模糊)查询客户退住登记信息列表

    int auditBackdown(Integer id, Integer auditStatus, String auditPerson);// 审核客户退住申请

    int addBackdown(Backdown backdown);// 新增退住申请

    Backdown getBackdownById(Integer id);// 按ID查询退住登记

    List<Backdown> getBackdownsBySteward(Integer stewardId, String customerName);// 查询退住申请列表

}