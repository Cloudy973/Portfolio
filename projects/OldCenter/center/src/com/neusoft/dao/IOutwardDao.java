package com.neusoft.dao;

import com.neusoft.entity.Outward;

import java.util.Date;
import java.util.List;

public interface IOutwardDao {

    // 管理员浏览外出登记信息
    List<Outward> getAllOutwards();

    // 根据客户姓名(模糊)查询客户外出登记信息列表
    List<Outward> getOutwardsByCustomerName(String customerName);

    // 审核客户外出申请，审核通过时修改当前客户使用的床位状态为“外出”
    int auditOutward(Integer id, Integer auditStatus, String auditPerson);

    // 健康管家可以为自己服务的客户提出外出申请
    int addOutward(Outward outward);

    // 按ID查询外出登记
    Outward getOutwardById(Integer id);

    // 查询某位健康管家所服务客户的外出申请列表
    List<Outward> getOutwardsBySteward(Integer stewardId, String customerName);

    // 登记实际回院时间同时把该客户床位状态外出恢复为有人
    int registerReturn(Integer outwardId, Date actualReturnTime);

}