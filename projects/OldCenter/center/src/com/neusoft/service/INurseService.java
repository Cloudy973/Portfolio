package com.neusoft.service;

import com.neusoft.entity.Customer;
import com.neusoft.entity.CustomerNurseItem;
import com.neusoft.entity.NurseContent;
import com.neusoft.entity.NurseLevel;
import com.neusoft.entity.NurseRecord;

import java.util.Date;
import java.util.List;

public interface INurseService {

    List<NurseLevel> queryLevels(Integer levelStatus); // 查护理级别

    int addLevel(String levelName, Integer levelStatus); // 新增护理级别

    int updateLevelStatus(Integer id, Integer levelStatus); // 改护理级别状态

    List<NurseContent> getAssignedProjects(Integer levelId); // 查某级别已配置的项目

    List<NurseContent> getAllEnabledProjects(); // 查所有启用的项目

    void addProjectToLevel(Integer levelId, Integer itemId); // 给级别加项目

    void removeProjectFromLevel(Integer levelId, Integer itemId); // 从级别移除项目

    List<NurseContent> queryContents(Integer status, String nursingName); // 查护理项目

    int addContent(NurseContent content); // 新增护理项目

    int updateContent(NurseContent content); // 改护理项目

    int deleteContent(Integer id); // 删护理项目

    List<Customer> queryCustomers(String name, Integer elderType); // 查客户

    void setCustomerLevel(Integer customerId, Integer levelId, List<Integer> itemIds); // 设置客户护理级别

    void removeCustomerLevel(Integer customerId); // 移除客户护理级别

    List<CustomerNurseItem> getCustomerLevelItems(Integer customerId, Integer levelId); // 查客户某级别的项目

    List<NurseRecord> queryRecords(Integer customerId, String customerName); // 查护理记录

    int deleteRecord(Integer id); // 删护理记录

    List<CustomerNurseItem> queryCustomerItems(Integer customerId, String itemName); // 查客户买的项目

    int addNurseRecord(NurseRecord record); // 加护理记录，扣数量

    int renewCustomerItem(Integer id, Integer addNumber, Date maturityTime); // 续费

    int removeCustomerItem(Integer id); // 移除客户买的项目

    int buyCustomerItem(Integer customerId, Integer itemId, Integer number, Date maturityTime); // 购买护理项目
}
