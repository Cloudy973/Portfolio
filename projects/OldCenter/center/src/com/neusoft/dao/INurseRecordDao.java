package com.neusoft.dao;

import com.neusoft.entity.NurseRecord;

import java.util.Date;
import java.util.List;

public interface INurseRecordDao {

    // 查询护理记录。
    // 0-显示 1-已隐藏
    List<NurseRecord> query(Integer customerId, Integer itemId, Integer userId, Integer isDeleted);

    // 新增护理记录
    int insertAndDeduct(NurseRecord record);

    // 逻辑删除护理记录
    int logicalDelete(Integer id);

    // 查询客户某个护理项目当前可用的护理数量
    int getAvailableNumber(Integer customerId, Integer itemId);

    // 按客户与时间范围查询记录条数
    int countByCustomerAndPeriod(Integer customerId, Date from, Date to);

}