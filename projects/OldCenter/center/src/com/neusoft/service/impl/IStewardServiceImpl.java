package com.neusoft.service.impl;

import com.neusoft.common.Common;
import com.neusoft.dao.IBackdownDao;
import com.neusoft.dao.ICustomerDao;
import com.neusoft.dao.ICustomerNurseItemDao;
import com.neusoft.dao.INurseContentDao;
import com.neusoft.dao.INurseRecordDao;
import com.neusoft.dao.IOutwardDao;
import com.neusoft.dao.IUserDao;
import com.neusoft.dao.impl.IBackdownDaoImpl;
import com.neusoft.dao.impl.ICustomerDaoImpl;
import com.neusoft.dao.impl.ICustomerNurseItemDaoImpl;
import com.neusoft.dao.impl.INurseContentDaoImpl;
import com.neusoft.dao.impl.INurseRecordDaoImpl;
import com.neusoft.dao.impl.IOutwardDaoImpl;
import com.neusoft.dao.impl.IUserDaoImpl;
import com.neusoft.entity.Backdown;
import com.neusoft.entity.Customer;
import com.neusoft.entity.CustomerNurseItem;
import com.neusoft.entity.NurseContent;
import com.neusoft.entity.NurseRecord;
import com.neusoft.entity.Outward;
import com.neusoft.entity.User;
import com.neusoft.service.IStewardService;

import java.util.Date;
import java.util.List;

public class IStewardServiceImpl implements IStewardService {

    private final ICustomerDao customerDao = new ICustomerDaoImpl();
    private final IUserDao userDao = new IUserDaoImpl();
    private final ICustomerNurseItemDao itemDao = new ICustomerNurseItemDaoImpl();
    private final INurseContentDao contentDao = new INurseContentDaoImpl();
    private final INurseRecordDao recordDao = new INurseRecordDaoImpl();
    private final IOutwardDao outwardDao = new IOutwardDaoImpl();
    private final IBackdownDao backdownDao = new IBackdownDaoImpl();

    @Override
    public List<User> queryStewards(String name) {
        return userDao.queryUsers(name, Common.ROLE_STEWARD);
    }

    @Override
    public List<Customer> getCustomersWithoutSteward(String name) {
        return customerDao.getCustomersWithoutSteward(name);
    }

    @Override
    public List<Customer> getServedCustomers(Integer stewardId, String name) {
        return customerDao.getCustomersBySteward(stewardId, name);
    }

    @Override
    public void assignCustomer(Integer stewardId, Integer customerId) {
        User steward = userDao.getUserById(stewardId);
        if (steward == null || !Common.ROLE_STEWARD.equals(steward.getRoleId())) {
            throw new RuntimeException("健康管家不存在");
        }
        Customer customer = customerDao.getCustomerById(customerId);
        if (customer == null) {
            throw new RuntimeException("客户不存在或已退住");
        }
        if (customer.getUserId() != null && customer.getUserId() > 0) {
            throw new RuntimeException("该客户已分配管家，请先将其移出原管家的服务列表");
        }
        customerDao.bindSteward(customerId, stewardId);
    }

    @Override
    public void removeCustomer(Integer stewardId, Integer customerId) {
        Customer customer = customerDao.getCustomerById(customerId);
        if (customer == null) {
            throw new RuntimeException("客户不存在或已退住");
        }
        if (customer.getUserId() == null || !customer.getUserId().equals(stewardId)) {
            throw new RuntimeException("该客户不在当前管家的服务列表中");
        }
        customerDao.bindSteward(customerId, null);
    }

    @Override
    public List<CustomerNurseItem> queryFollowItems(Integer customerId, String itemName) {
        return itemDao.queryByCustomer(customerId, itemName, Common.SHOWN);
    }

    @Override
    public int renewItem(Integer id, Integer addNumber, Date maturityTime) {
        Integer number = addNumber == null ? Common.DEFAULT_BUY_NUMBER : addNumber;
        return itemDao.renew(id, number, maturityTime);
    }

    @Override
    public int removeItem(Integer id) {
        return itemDao.logicalDelete(id);
    }

    @Override
    public int buyItem(Integer customerId, Integer itemId, Integer number, Date maturityTime) {
        NurseContent content = contentDao.getContentById(itemId);
        if (content == null) {
            throw new RuntimeException("护理项目不存在");
        }
        if (!Common.STATUS_ENABLED.equals(content.getStatus())) {
            throw new RuntimeException("护理项目「" + content.getNursingName() + "」已停用，无法购买");
        }
        if (itemDao.hasItem(customerId, itemId)) {
            throw new RuntimeException("该客户已拥有「" + content.getNursingName() + "」，请使用续费功能");
        }
        Date now = new Date();
        CustomerNurseItem item = new CustomerNurseItem();
        item.setCustomerId(customerId);
        item.setItemId(itemId);
        item.setNurseNumber(number == null || number <= 0 ? Common.DEFAULT_BUY_NUMBER : number);
        item.setBuyTime(now);
        item.setMaturityTime(maturityTime == null ? now : maturityTime);
        return itemDao.insert(item);
    }

    @Override
    public int doDailyCare(NurseRecord record) {
        if (record.getNursingTime() == null) {
            record.setNursingTime(new Date());
        }
        return recordDao.insertAndDeduct(record);
    }

    @Override
    public List<NurseRecord> queryRecords(Integer customerId, String customerName) {
        Integer cid = customerId;
        if (cid == null && customerName != null && !customerName.trim().isEmpty()) {
            List<Customer> all = customerDao.queryCustomers(customerName, null, null);
            if (!all.isEmpty()) {
                cid = all.get(0).getId();
            }
        }
        return recordDao.query(cid, null, null, Common.SHOWN);
    }

    @Override
    public int deleteRecord(Integer id) {
        return recordDao.logicalDelete(id);
    }

    @Override
    public int submitOutward(Outward outward, Integer stewardId) {
        checkServedCustomer(outward.getCustomerId(), stewardId);
        if (outward.getOutgoingtime() == null || outward.getExpectedreturntime() == null) {
            throw new RuntimeException("请填写外出时间和预计回院时间");
        }
        if (outward.getExpectedreturntime().before(outward.getOutgoingtime())) {
            throw new RuntimeException("预计回院时间不能早于外出时间");
        }
        outward.setAuditstatus(Common.AUDIT_SUBMITTED);
        outward.setAuditperson(null);
        outward.setAudittime(null);
        return outwardDao.addOutward(outward);
    }

    @Override
    public List<Outward> queryOutwards(Integer stewardId, String customerName) {
        return outwardDao.getOutwardsBySteward(stewardId, customerName);
    }

    @Override
    public void registerReturn(Integer outwardId, Date actualReturnTime) {
        Outward outward = outwardDao.getOutwardById(outwardId);
        if (outward == null) {
            throw new RuntimeException("该外出申请不存在");
        }
        if (!Common.AUDIT_AGREE.equals(outward.getAuditstatus())) {
            throw new RuntimeException("该外出申请尚未审批通过，无法登记回院时间");
        }
        if (outward.getActualreturntime() != null) {
            throw new RuntimeException("该外出申请已登记过回院时间");
        }
        outwardDao.registerReturn(outwardId, actualReturnTime);
    }

    @Override
    public int submitBackdown(Backdown backdown, Integer stewardId) {
        checkServedCustomer(backdown.getCustomerId(), stewardId);
        if (backdown.getRetreattype() == null) {
            throw new RuntimeException("请选择退住类型");
        }
        if (backdown.getRetreattime() == null) {
            throw new RuntimeException("请选择退住时间");
        }
        backdown.setAuditstatus(Common.AUDIT_SUBMITTED);
        backdown.setAuditperson(null);
        backdown.setAudittime(null);
        return backdownDao.addBackdown(backdown);
    }

    @Override
    public List<Backdown> queryBackdowns(Integer stewardId, String customerName) {
        return backdownDao.getBackdownsBySteward(stewardId, customerName);
    }

    private void checkServedCustomer(Integer customerId, Integer stewardId) {
        Customer customer = customerDao.getCustomerById(customerId);
        if (customer == null) {
            throw new RuntimeException("客户不存在或已退住");
        }
        if (customer.getUserId() == null || !customer.getUserId().equals(stewardId)) {
            throw new RuntimeException("只能为自己服务的客户提出申请，客户「"
                    + customer.getCustomerName() + "」不在您的服务列表中");
        }
    }
}
