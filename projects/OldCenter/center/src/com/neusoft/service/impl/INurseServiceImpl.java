package com.neusoft.service.impl;

import com.neusoft.common.Common;
import com.neusoft.dao.ICustomerDao;
import com.neusoft.dao.ICustomerNurseItemDao;
import com.neusoft.dao.INurseContentDao;
import com.neusoft.dao.INurseLevelDao;
import com.neusoft.dao.INurseRecordDao;
import com.neusoft.dao.impl.ICustomerDaoImpl;
import com.neusoft.dao.impl.ICustomerNurseItemDaoImpl;
import com.neusoft.dao.impl.INurseContentDaoImpl;
import com.neusoft.dao.impl.INurseLevelDaoImpl;
import com.neusoft.dao.impl.INurseRecordDaoImpl;
import com.neusoft.entity.Customer;
import com.neusoft.entity.CustomerNurseItem;
import com.neusoft.entity.NurseContent;
import com.neusoft.entity.NurseLevel;
import com.neusoft.entity.NurseRecord;
import com.neusoft.service.INurseService;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

public class INurseServiceImpl implements INurseService {

    private final INurseLevelDao levelDao = new INurseLevelDaoImpl();
    private final INurseContentDao contentDao = new INurseContentDaoImpl();
    private final ICustomerDao customerDao = new ICustomerDaoImpl();
    private final ICustomerNurseItemDao customerItemDao = new ICustomerNurseItemDaoImpl();
    private final INurseRecordDao recordDao = new INurseRecordDaoImpl();

    @Override
    public List<NurseLevel> queryLevels(Integer levelStatus) {
        Integer status = (levelStatus == null) ? Common.STATUS_ENABLED : levelStatus;
        return levelDao.getNurseLevelsByStatus(status);
    }

    @Override
    public int addLevel(String levelName, Integer levelStatus) {
        Integer status = (levelStatus == null) ? Common.STATUS_ENABLED : levelStatus;
        return levelDao.addNurseLevel(levelName, status);
    }

    @Override
    public int updateLevelStatus(Integer id, Integer levelStatus) {
        return levelDao.updateNurseLevelStatus(id, levelStatus);
    }

    @Override
    public List<NurseContent> getAssignedProjects(Integer levelId) {
        return levelDao.getAssignedProjectsByLevelId(levelId);
    }

    @Override
    public List<NurseContent> getAllEnabledProjects() {
        return levelDao.getAllEnabledProjects();
    }

    @Override
    public void addProjectToLevel(Integer levelId, Integer itemId) {
        List<NurseContent> assigned = levelDao.getAssignedProjectsByLevelId(levelId);
        for (NurseContent c : assigned) {
            if (c.getId().equals(itemId)) {
                throw new RuntimeException("该项目已配置在该级别下，无需重复添加");
            }
        }
        levelDao.addProjectToLevel(levelId, itemId);
    }

    @Override
    public void removeProjectFromLevel(Integer levelId, Integer itemId) {
        levelDao.removeProjectFromLevel(levelId, itemId);
    }

    @Override
    public List<NurseContent> queryContents(Integer status, String nursingName) {
        return contentDao.queryNurseContents(status, nursingName);
    }

    @Override
    public int addContent(NurseContent content) {
        if (content.getStatus() == null) {
            content.setStatus(Common.STATUS_ENABLED);
        }
        return contentDao.addNurseContent(content);
    }

    @Override
    public int updateContent(NurseContent content) {
        return contentDao.updateNurseContent(content);
    }

    @Override
    public int deleteContent(Integer id) {
        return contentDao.logicalDeleteNurseContent(id);
    }

    @Override
    public List<Customer> queryCustomers(String name, Integer elderType) {
        return customerDao.queryCustomers(name, elderType, null);
    }

    @Override
    public void setCustomerLevel(Integer customerId, Integer levelId, List<Integer> itemIds) {
        Customer customer = customerDao.getCustomerById(customerId);
        if (customer == null) {
            throw new RuntimeException("客户不存在或已退住");
        }
        if (customer.getLevelId() != null) {
            throw new RuntimeException("该客户已设置护理级别，如需更改请先移除原级别");
        }
        NurseLevel level = levelById(levelId);
        if (level == null) {
            throw new RuntimeException("护理级别不存在");
        }
        List<NurseContent> projects = levelDao.getAssignedProjectsByLevelId(levelId);
        if (projects.isEmpty()) {
            throw new RuntimeException("该护理级别尚未配置任何护理项目");
        }
        List<NurseContent> chosen = new ArrayList<>();
        if (itemIds == null || itemIds.isEmpty()) {
            chosen.addAll(projects);
        } else {
            for (NurseContent c : projects) {
                if (itemIds.contains(c.getId())) {
                    chosen.add(c);
                }
            }
        }

        Date now = new Date();
        Date maturity = plusMonths(now, Common.DEFAULT_MATURITY_MONTHS);
        List<CustomerNurseItem> items = new ArrayList<>();
        for (NurseContent c : chosen) {
            CustomerNurseItem item = new CustomerNurseItem();
            item.setCustomerId(customerId);
            item.setItemId(c.getId());
            item.setLevelId(levelId);
            item.setNurseNumber(Common.DEFAULT_BUY_NUMBER);
            item.setBuyTime(now);
            item.setMaturityTime(maturity);
            items.add(item);
        }
        customerItemDao.batchInsert(items);
        customerDao.updateLevelId(customerId, levelId);
    }

    @Override
    public void removeCustomerLevel(Integer customerId) {
        Customer customer = customerDao.getCustomerById(customerId);
        if (customer == null) {
            throw new RuntimeException("客户不存在或已退住");
        }
        if (customer.getLevelId() == null) {
            throw new RuntimeException("该客户尚未设置护理级别，无法移除");
        }
        Integer levelId = customer.getLevelId();
        customerItemDao.logicalDeleteByCustomerAndLevel(customerId, levelId);
        customerDao.updateLevelId(customerId, null);
    }

    @Override
    public List<CustomerNurseItem> getCustomerLevelItems(Integer customerId, Integer levelId) {
        return customerItemDao.getByCustomerAndLevel(customerId, levelId);
    }

    @Override
    public List<NurseRecord> queryRecords(Integer customerId, String customerName) {
        Integer cid = customerId;
        if (cid == null && customerName != null && !customerName.trim().isEmpty()) {
            List<Customer> matched = customerDao.queryCustomers(customerName, null, null);
            if (!matched.isEmpty()) {
                cid = matched.get(0).getId();
            }
        }
        return recordDao.query(cid, null, null, Common.SHOWN);
    }

    @Override
    public int deleteRecord(Integer id) {
        return recordDao.logicalDelete(id);
    }

    @Override
    public List<CustomerNurseItem> queryCustomerItems(Integer customerId, String itemName) {
        return customerItemDao.queryByCustomer(customerId, itemName, Common.SHOWN);
    }

    @Override
    public int addNurseRecord(NurseRecord record) {
        if (record.getNursingTime() == null) {
            record.setNursingTime(new Date());
        }
        return recordDao.insertAndDeduct(record);
    }

    @Override
    public int renewCustomerItem(Integer id, Integer addNumber, Date maturityTime) {
        Integer number = addNumber == null ? Common.DEFAULT_BUY_NUMBER : addNumber;
        return customerItemDao.renew(id, number, maturityTime);
    }

    @Override
    public int removeCustomerItem(Integer id) {
        return customerItemDao.logicalDelete(id);
    }

    @Override
    public int buyCustomerItem(Integer customerId, Integer itemId, Integer number, Date maturityTime) {
        NurseContent content = contentDao.getContentById(itemId);
        if (content == null) {
            throw new RuntimeException("护理项目不存在");
        }
        if (!Common.STATUS_ENABLED.equals(content.getStatus())) {
            throw new RuntimeException("护理项目「" + content.getNursingName() + "」已停用，无法购买");
        }
        if (customerItemDao.hasItem(customerId, itemId)) {
            throw new RuntimeException("该客户已拥有「" + content.getNursingName() + "」，请使用续费功能");
        }
        Date now = new Date();
        CustomerNurseItem item = new CustomerNurseItem();
        item.setCustomerId(customerId);
        item.setItemId(itemId);
        item.setNurseNumber(number == null || number <= 0 ? Common.DEFAULT_BUY_NUMBER : number);
        item.setBuyTime(now);
        item.setMaturityTime(maturityTime == null ? now : maturityTime);
        return customerItemDao.insert(item);
    }

    private NurseLevel levelById(Integer levelId) {
        for (NurseLevel l : levelDao.getNurseLevelsByStatus(null)) {
            if (l.getId() != null && l.getId().equals(levelId)) {
                return l;
            }
        }
        return null;
    }

    private Date plusMonths(Date base, int months) {
        Calendar c = Calendar.getInstance();
        c.setTime(base);
        c.add(Calendar.MONTH, months);
        return c.getTime();
    }
}
