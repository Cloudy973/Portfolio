package com.neusoft.dao.impl;

import com.neusoft.common.Common;
import com.neusoft.dao.ICustomerDao;
import com.neusoft.entity.Customer;
import com.neusoft.util.JDBCUtil;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ICustomerDaoImpl implements ICustomerDao {

    @Override
    public int insert(Customer customer) {
        try {
            return insertAndGetId(customer);
        } catch (Exception e) {
            throw new RuntimeException("新增客户信息失败", e);
        }
    }

    // 入住登记
    @Override
    public int insertAndGetId(Customer customer) {
        try {
            JDBCUtil.initConnection();
            JDBCUtil.getConnection().setAutoCommit(false);
            // 插入客户信息
            String sql = "INSERT INTO customer (" + "create_time, create_by, update_time, update_by, " + "is_deleted, nickname, username, password, sex, email, " + "phone_number, role_id, customer_name, customer_age, " + "customer_sex, idcard, room_no, building_no, " + "checkin_date, expiration_date, contact_tel, bed_id, " + "birthday, blood_type, filepath, family_member, " + "psychosomatic_state, attention, height, weight, " + "user_id, level_id" + ") VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)";

            JDBCUtil.initPreparedStatement(sql);

            List<Object> list = new ArrayList<>();
            list.add(customer.getCreateTime());
            list.add(customer.getCreateBy());
            list.add(customer.getUpdateTime());
            list.add(customer.getUpdateBy());
            list.add(customer.getIsDeleted() == null ? Common.SHOWN : customer.getIsDeleted());

            list.add(customer.getNickname());
            list.add(customer.getUsername());
            list.add(customer.getPassword());
            list.add(customer.getSex());
            list.add(customer.getEmail());
            list.add(customer.getPhoneNumber());
            list.add(customer.getRoleId());

            list.add(customer.getCustomerName());
            list.add(customer.getCustomerAge());
            list.add(customer.getCustomerSex());
            list.add(customer.getIdcard());
            list.add(customer.getRoomNo());
            list.add(customer.getBuildingNo());
            list.add(customer.getCheckinDate());
            list.add(customer.getExpirationDate());

            list.add(customer.getContactTel());
            list.add(customer.getBedId());
            list.add(customer.getBirthday());
            list.add(customer.getBloodType());

            list.add(customer.getFilepath() == null ? "" : customer.getFilepath());
            list.add(customer.getFamilyMember());

            list.add(customer.getPsychosomaticState());
            list.add(customer.getAttention());
            list.add(customer.getHeight());
            list.add(customer.getWeight());
            list.add(customer.getUserId());
            list.add(customer.getLevelId());

            JDBCUtil.initPreparedSql(list);
            int rows = JDBCUtil.executeUpdate(null);

            if (rows <= 0) {
                throw new RuntimeException("客户信息写入失败，影响行数为 0");
            }

            int customerId = JDBCUtil.getLastInsertId();
            if (customerId <= 0) {
                throw new RuntimeException("未能获取新客户的自增ID");
            }

            // 把所选床位改为有人
            Integer bedId = customer.getBedId();
            if (bedId != null && bedId > 0) {
                String updateBedSql = "UPDATE bed SET bed_status = ? WHERE id = ? AND bed_status = ?";
                JDBCUtil.initPreparedStatement(updateBedSql);
                List<Object> bedParams = new ArrayList<>();
                bedParams.add(Common.BED_STATUS_OCCUPIED);
                bedParams.add(bedId);
                bedParams.add(Common.BED_STATUS_FREE);
                JDBCUtil.initPreparedSql(bedParams);
                int bedRows = JDBCUtil.executeUpdate(null);

                if (bedRows <= 0) {
                    throw new RuntimeException("所选床位不是空闲状态，无法办理入住");
                }

                // 写入床位使用详情
                String bedDetailsSql = "INSERT INTO beddetails " + "(start_date, end_date, bed_details, customer_id, bed_id, is_deleted) " + "VALUES (?, ?, ?, ?, ?, ?)";
                JDBCUtil.initPreparedStatement(bedDetailsSql);
                List<Object> bdParams = new ArrayList<>();
                bdParams.add(customer.getCheckinDate());
                bdParams.add(customer.getExpirationDate());
                bdParams.add(customer.getCustomerName() + " 入住 " + customer.getRoomNo() + " 房间");
                bdParams.add(customerId);
                bdParams.add(bedId);
                bdParams.add(Common.SHOWN);
                JDBCUtil.initPreparedSql(bdParams);
                JDBCUtil.executeUpdate(null);
            }

            JDBCUtil.getConnection().commit();
            return customerId;

        } catch (Exception e) {
            try {
                JDBCUtil.getConnection().rollback();
            } catch (SQLException rollbackError) {
                System.out.println("数据库撤销操作失败：" + rollbackError.getMessage());
            }

            throw new RuntimeException("入住登记失败：" + e.getMessage(), e);
        } finally {
            JDBCUtil.close();
        }
    }

    @Override
    public int deleteCustomer(Integer id) {
        try {
            JDBCUtil.initConnection();
            JDBCUtil.getConnection().setAutoCommit(false);

            // 查询该客户当前关联的床位号
            String selectSql = "SELECT bed_id FROM customer WHERE id = ?";
            JDBCUtil.initPreparedStatement(selectSql);
            List<Object> list1 = new ArrayList<>();
            list1.add(id);
            JDBCUtil.initPreparedSql(list1);
            JDBCUtil.executeQuery(null);
            ResultSet rs = JDBCUtil.getResultSet();

            Integer bedId = null;
            if (rs.next()) {
                bedId = rs.getInt("bed_id");
            }

            // 客户信息逻辑删除
            String deleteCustSql = "UPDATE customer SET is_deleted = ?, update_time = NOW() WHERE id = ?";
            JDBCUtil.initPreparedStatement(deleteCustSql);
            List<Object> list2 = new ArrayList<>();
            list2.add(Common.HIDDEN);
            list2.add(id);
            JDBCUtil.initPreparedSql(list2);
            int rows = JDBCUtil.executeUpdate(null);

            // 修改当前客户的床位状态为空闲 1 空闲）
            if (bedId != null && bedId > 0) {
                String updateBedSql = "UPDATE bed SET bed_status = ? WHERE id = ?";
                JDBCUtil.initPreparedStatement(updateBedSql);
                List<Object> list3 = new ArrayList<>();
                list3.add(Common.BED_STATUS_FREE);
                list3.add(bedId);
                JDBCUtil.initPreparedSql(list3);
                JDBCUtil.executeUpdate(null);
            }

            // 床位使用详情信息逻辑删除
            String updateBedDetailsSql = "UPDATE beddetails SET is_deleted = ? WHERE customer_id = ? AND is_deleted = ?";
            JDBCUtil.initPreparedStatement(updateBedDetailsSql);
            List<Object> list4 = new ArrayList<>();
            list4.add(Common.HIDDEN);
            list4.add(id);
            list4.add(Common.SHOWN);
            JDBCUtil.initPreparedSql(list4);
            JDBCUtil.executeUpdate(null);

            JDBCUtil.getConnection().commit();
            return rows;

        } catch (Exception e) {
            try {
                JDBCUtil.getConnection().rollback();
            } catch (SQLException rollbackError) {
                System.out.println("数据库撤销操作失败：" + rollbackError.getMessage());
            }

            throw new RuntimeException("删除客户信息失败", e);
        } finally {
            JDBCUtil.close();
        }
    }

    // 按客户姓名模糊查询
    @Override
    public List<Customer> getCustomersByName(String name) {
        List<Customer> list = new ArrayList<>();
        try {
            JDBCUtil.initConnection();

            String sql = "SELECT * FROM customer " + "WHERE is_deleted = ? " + "AND customer_name LIKE ? " + "ORDER BY id";

            JDBCUtil.initPreparedStatement(sql);
            List<Object> params = new ArrayList<>();
            params.add(Common.SHOWN);
            params.add("%" + (name == null ? "" : name.trim()) + "%");
            JDBCUtil.initPreparedSql(params);
            JDBCUtil.executeQuery(null);

            ResultSet resultSet = JDBCUtil.getResultSet();
            while (resultSet.next()) {
                list.add(getCustomer(resultSet));
            }
            return list;
        } catch (SQLException e) {
            throw new RuntimeException("按姓名查询客户失败", e);
        } finally {
            JDBCUtil.close();
        }
    }

    @Override
    public int updateCustomer(Customer customer) {
        try {
            JDBCUtil.initConnection();
            JDBCUtil.getConnection().setAutoCommit(false);

            // 查询原有的合同到期时间
            String selectSql = "SELECT expiration_date FROM customer WHERE id = ?";
            JDBCUtil.initPreparedStatement(selectSql);
            List<Object> list1 = new ArrayList<>();
            list1.add(customer.getId());
            JDBCUtil.initPreparedSql(list1);
            JDBCUtil.executeQuery(null);
            ResultSet rs = JDBCUtil.getResultSet();

            java.util.Date oldExpirationDate = null;
            if (rs.next()) {
                oldExpirationDate = rs.getDate("expiration_date");
            }

            // 更新客户基本信息
            String updateCustSql = "UPDATE customer SET " + "customer_name = ?, customer_sex = ?, idcard = ?, " + "room_no = ?, building_no = ?, checkin_date = ?, " + "expiration_date = ?, contact_tel = ?, bed_id = ?, " + "birthday = ?, blood_type = ?, family_member = ?, " + "psychosomatic_state = ?, attention = ?, " + "customer_age = ?, update_time = NOW() " + "WHERE id = ?";
            JDBCUtil.initPreparedStatement(updateCustSql);
            List<Object> list2 = new ArrayList<>();
            list2.add(customer.getCustomerName());
            list2.add(customer.getCustomerSex());
            list2.add(customer.getIdcard());
            list2.add(customer.getRoomNo());
            list2.add(customer.getBuildingNo());
            list2.add(customer.getCheckinDate());
            list2.add(customer.getExpirationDate());
            list2.add(customer.getContactTel());
            list2.add(customer.getBedId());
            list2.add(customer.getBirthday());
            list2.add(customer.getBloodType());
            list2.add(customer.getFamilyMember());
            list2.add(customer.getPsychosomaticState());
            list2.add(customer.getAttention());
            list2.add(customer.getCustomerAge());
            list2.add(customer.getId());
            JDBCUtil.initPreparedSql(list2);
            int rows = JDBCUtil.executeUpdate(null);

            // 如果合同到期时间发生改变，更新用户当前生效的床位信息的退住时间为改变的合同日期
            boolean expirationChanged = customer.getExpirationDate() != null && !customer.getExpirationDate()
                                                                                         .equals(oldExpirationDate);

            if (expirationChanged) {
                String updateBedDetailsSql = "UPDATE beddetails SET end_date = ? " + "WHERE customer_id = ? AND is_deleted = ?";
                JDBCUtil.initPreparedStatement(updateBedDetailsSql);
                List<Object> list3 = new ArrayList<>();
                list3.add(customer.getExpirationDate());
                list3.add(customer.getId());
                list3.add(Common.SHOWN);
                JDBCUtil.initPreparedSql(list3);
                JDBCUtil.executeUpdate(null);
            }

            JDBCUtil.getConnection().commit();
            return rows;

        } catch (Exception e) {
            try {
                JDBCUtil.getConnection().rollback();
            } catch (SQLException rollbackError) {
                System.out.println("数据库撤销操作失败：" + rollbackError.getMessage());
            }

            throw new RuntimeException("修改客户信息失败", e);
        } finally {
            JDBCUtil.close();
        }
    }

    @Override
    public Customer getCustomerById(Integer id) {
        try {
            JDBCUtil.initConnection();

            String sql = "SELECT * FROM customer WHERE id = ? AND is_deleted = ?";
            JDBCUtil.initPreparedStatement(sql);

            List<Object> list = new ArrayList<>();
            list.add(id);
            list.add(Common.SHOWN);
            JDBCUtil.initPreparedSql(list);
            JDBCUtil.executeQuery(null);

            ResultSet resultSet = JDBCUtil.getResultSet();
            if (resultSet.next()) {
                return getCustomer(resultSet);
            }
            return null;
        } catch (SQLException e) {
            throw new RuntimeException("按ID查询客户失败", e);
        } finally {
            JDBCUtil.close();
        }
    }

    // 查询全部未删除的客户
    @Override
    public List<Customer> getAllCustomers() {
        List<Customer> list = new ArrayList<>();
        try {
            JDBCUtil.initConnection();
            String sql = "SELECT * FROM customer WHERE is_deleted = ? ORDER BY id";
            JDBCUtil.initPreparedStatement(sql);
            List<Object> params = new ArrayList<>();
            params.add(Common.SHOWN);
            JDBCUtil.initPreparedSql(params);
            JDBCUtil.executeQuery(null);

            ResultSet rs = JDBCUtil.getResultSet();
            while (rs.next()) {
                list.add(getCustomer(rs));
            }
            return list;
        } catch (SQLException e) {
            throw new RuntimeException("查询客户列表失败", e);
        } finally {
            JDBCUtil.close();
        }
    }

    // 组合查询：客户姓名 老人类型  是否已分配健康管家
    // 1 自理老人 2 护理老人
    @Override
    public List<Customer> queryCustomers(String name, Integer elderType, Integer stewardId) {
        List<Customer> list = new ArrayList<>();
        try {
            JDBCUtil.initConnection();

            String sql = "SELECT * FROM customer WHERE is_deleted = ?";
            List<Object> params = new ArrayList<>();
            params.add(Common.SHOWN);

            if (name != null && !name.trim().isEmpty()) {
                sql = sql + " AND customer_name LIKE ?";
                params.add("%" + name.trim() + "%");
            }

            // 老人类型
            if (Common.CUSTOMER_TYPE_SELF_CARE.equals(elderType)) {
                sql = sql + " AND level_id IS NULL";
            } else if (Common.CUSTOMER_TYPE_NURSING.equals(elderType)) {
                sql = sql + " AND level_id IS NOT NULL";
            }

            // 是否分配健康管家
            if (stewardId != null) {
                sql = sql + " AND user_id = ?";
                params.add(stewardId);
            }

            sql = sql + " ORDER BY id";

            JDBCUtil.initPreparedStatement(sql);
            JDBCUtil.initPreparedSql(params);
            JDBCUtil.executeQuery(null);

            ResultSet rs = JDBCUtil.getResultSet();
            while (rs.next()) {
                list.add(getCustomer(rs));
            }
            return list;
        } catch (SQLException e) {
            throw new RuntimeException("组合查询客户列表失败", e);
        } finally {
            JDBCUtil.close();
        }
    }

    @Override
    public int bindSteward(Integer customerId, Integer stewardId) {
        try {
            JDBCUtil.initConnection();
            String sql = "UPDATE customer SET user_id = ?, update_time = NOW() " + "WHERE id = ? AND is_deleted = ?";
            JDBCUtil.initPreparedStatement(sql);
            List<Object> params = new ArrayList<>();
            params.add(stewardId);
            params.add(customerId);
            params.add(Common.SHOWN);
            JDBCUtil.initPreparedSql(params);
            return JDBCUtil.executeUpdate(null);
        } catch (Exception e) {
            throw new RuntimeException("设置服务对象失败", e);
        } finally {
            JDBCUtil.close();
        }
    }

    @Override
    public int updateLevelId(Integer customerId, Integer levelId) {
        try {
            JDBCUtil.initConnection();
            String sql = "UPDATE customer SET level_id = ?, update_time = NOW() WHERE id = ?";
            JDBCUtil.initPreparedStatement(sql);
            List<Object> params = new ArrayList<>();
            params.add(levelId);
            params.add(customerId);
            JDBCUtil.initPreparedSql(params);
            return JDBCUtil.executeUpdate(null);
        } catch (Exception e) {
            throw new RuntimeException("更新客户护理级别失败", e);
        } finally {
            JDBCUtil.close();
        }
    }

    @Override
    public List<Customer> getCustomersWithoutSteward(String name) {
        List<Customer> list = new ArrayList<>();
        try {
            JDBCUtil.initConnection();
            String sql = "SELECT * FROM customer WHERE is_deleted = ? " + "AND (user_id IS NULL OR user_id <= 0) ";
            List<Object> params = new ArrayList<>();
            params.add(Common.SHOWN);

            if (name != null && !name.trim().isEmpty()) {
                sql = sql + "AND customer_name LIKE ? ";
                params.add("%" + name.trim() + "%");
            }
            sql = sql + "ORDER BY id";

            JDBCUtil.initPreparedStatement(sql);
            JDBCUtil.initPreparedSql(params);
            JDBCUtil.executeQuery(null);

            ResultSet rs = JDBCUtil.getResultSet();
            while (rs.next()) {
                list.add(getCustomer(rs));
            }
            return list;
        } catch (SQLException e) {
            throw new RuntimeException("查询无管家客户失败", e);
        } finally {
            JDBCUtil.close();
        }
    }

    @Override
    public List<Customer> getCustomersBySteward(Integer stewardId, String name) {
        List<Customer> list = new ArrayList<>();
        try {
            JDBCUtil.initConnection();

            String sql = "SELECT * FROM customer WHERE is_deleted = ? AND user_id = ? ";
            List<Object> params = new ArrayList<>();
            params.add(Common.SHOWN);
            params.add(stewardId);

            if (name != null && !name.trim().isEmpty()) {
                sql = sql + "AND customer_name LIKE ? ";
                params.add("%" + name.trim() + "%");
            }
            sql = sql + "ORDER BY id";

            JDBCUtil.initPreparedStatement(sql);
            JDBCUtil.initPreparedSql(params);
            JDBCUtil.executeQuery(null);

            ResultSet rs = JDBCUtil.getResultSet();
            while (rs.next()) {
                list.add(getCustomer(rs));
            }
            return list;
        } catch (SQLException e) {
            throw new RuntimeException("查询该管家服务的客户失败", e);
        } finally {
            JDBCUtil.close();
        }
    }

    private Customer getCustomer(ResultSet rs) throws SQLException {
        Customer customer = new Customer();

        customer.setId(rs.getInt("id"));
        customer.setCreateTime(rs.getDate("create_time"));
        customer.setCreateBy(rs.getString("create_by") == null ? null : Integer.parseInt(rs.getString("create_by")));
        customer.setUpdateTime(rs.getDate("update_time"));
        customer.setUpdateBy(rs.getString("update_by") == null ? null : Integer.parseInt(rs.getString("update_by")));
        customer.setIsDeleted(rs.getInt("is_deleted"));

        customer.setNickname(rs.getString("nickname"));
        customer.setUsername(rs.getString("username"));
        customer.setPassword(rs.getString("password"));
        customer.setSex(rs.getString("sex") == null ? null : Integer.parseInt(rs.getString("sex")));
        customer.setEmail(rs.getString("email"));
        customer.setPhoneNumber(rs.getString("phone_number"));
        customer.setRoleId(rs.getString("role_id") == null ? null : Integer.parseInt(rs.getString("role_id")));

        customer.setCustomerName(rs.getString("customer_name"));
        customer.setCustomerAge(rs.getInt("customer_age"));
        customer.setCustomerSex(rs.getInt("customer_sex"));
        customer.setIdcard(rs.getString("idcard"));
        customer.setRoomNo(rs.getString("room_no"));
        customer.setBuildingNo(rs.getString("building_no"));
        customer.setCheckinDate(rs.getDate("checkin_date"));
        customer.setExpirationDate(rs.getDate("expiration_date"));
        customer.setContactTel(rs.getString("contact_tel"));
        customer.setBedId(rs.getString("bed_id") == null ? null : Integer.parseInt(rs.getString("bed_id")));
        customer.setPsychosomaticState(rs.getString("psychosomatic_state"));
        customer.setAttention(rs.getString("attention"));
        customer.setBirthday(rs.getDate("birthday"));
        customer.setHeight(rs.getString("height"));
        customer.setWeight(rs.getString("weight"));
        customer.setBloodType(rs.getString("blood_type"));
        customer.setFilepath(rs.getString("filepath"));
        customer.setUserId(rs.getString("user_id") == null ? null : Integer.parseInt(rs.getString("user_id")));
        customer.setLevelId(rs.getString("level_id") == null ? null : Integer.parseInt(rs.getString("level_id")));
        customer.setFamilyMember(rs.getString("family_member"));

        return customer;
    }

}
