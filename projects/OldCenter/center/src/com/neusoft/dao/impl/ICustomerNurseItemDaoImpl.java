package com.neusoft.dao.impl;

import com.neusoft.common.Common;
import com.neusoft.dao.ICustomerNurseItemDao;
import com.neusoft.entity.CustomerNurseItem;
import com.neusoft.util.JDBCUtil;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class ICustomerNurseItemDaoImpl implements ICustomerNurseItemDao {

    private static final String BASE_SELECT = "SELECT cni.id, cni.item_id, cni.custormer_id AS customer_id, cni.level_id, " + "cni.nurse_number, cni.is_deleted, cni.buy_time, cni.maturity_time, " + "nc.serial_number, nc.nursing_name, nc.service_price, " + "nc.execution_cycle, nc.execution_times, nc.status AS item_status, " + "c.customer_name " + "FROM customernurseitem cni " + "LEFT JOIN nursecontent nc ON cni.item_id = nc.id " + "LEFT JOIN customer c ON cni.custormer_id = c.id ";

    @Override
    public List<CustomerNurseItem> queryByCustomer(Integer customerId, String itemName, Integer isDeleted) {
        List<CustomerNurseItem> list = new ArrayList<>();
        try {
            JDBCUtil.initConnection();

            String sql = BASE_SELECT + "WHERE cni.custormer_id = ? ";
            List<Object> params = new ArrayList<>();
            params.add(customerId);

            sql = sql + "AND cni.is_deleted = ? ";
            params.add(isDeleted == null ? Common.SHOWN : isDeleted);

            if (itemName != null && !itemName.trim().isEmpty()) {
                sql = sql + "AND nc.nursing_name LIKE ? ";
                params.add("%" + itemName.trim() + "%");
            }
            sql = sql + "ORDER BY cni.id";

            JDBCUtil.initPreparedStatement(sql);
            JDBCUtil.initPreparedSql(params);
            JDBCUtil.executeQuery(null);
            return mapList(JDBCUtil.getResultSet());
        } catch (SQLException e) {
            throw new RuntimeException("查询客户护理项目失败", e);
        } finally {
            JDBCUtil.close();
        }
    }

    @Override
    public CustomerNurseItem getById(Integer id) {
        try {
            JDBCUtil.initConnection();
            String sql = BASE_SELECT + "WHERE cni.id = ?";
            JDBCUtil.initPreparedStatement(sql);
            List<Object> params = new ArrayList<>();
            params.add(id);
            JDBCUtil.initPreparedSql(params);
            JDBCUtil.executeQuery(null);
            List<CustomerNurseItem> list = mapList(JDBCUtil.getResultSet());
            return list.isEmpty() ? null : list.get(0);
        } catch (SQLException e) {
            throw new RuntimeException("按ID查询客户护理项目失败", e);
        } finally {
            JDBCUtil.close();
        }
    }

    @Override
    public List<CustomerNurseItem> getByCustomerAndLevel(Integer customerId, Integer levelId) {
        List<CustomerNurseItem> list = new ArrayList<>();
        try {
            JDBCUtil.initConnection();
            String sql = BASE_SELECT + "WHERE cni.custormer_id = ? AND cni.level_id = ? AND cni.is_deleted = ? ORDER BY cni.id";
            JDBCUtil.initPreparedStatement(sql);
            List<Object> params = new ArrayList<>();
            params.add(customerId);
            params.add(levelId);
            params.add(Common.SHOWN);
            JDBCUtil.initPreparedSql(params);
            JDBCUtil.executeQuery(null);
            return mapList(JDBCUtil.getResultSet());
        } catch (SQLException e) {
            throw new RuntimeException("查询客户在指定级别下的护理项目失败", e);
        } finally {
            JDBCUtil.close();
        }
    }

    @Override
    public boolean hasItem(Integer customerId, Integer itemId) {
        try {
            JDBCUtil.initConnection();
            String sql = "SELECT COUNT(*) AS cnt FROM customernurseitem " + "WHERE custormer_id = ? AND item_id = ? AND is_deleted = ?";
            JDBCUtil.initPreparedStatement(sql);
            List<Object> params = new ArrayList<>();
            params.add(customerId);
            params.add(itemId);
            params.add(Common.SHOWN);
            JDBCUtil.initPreparedSql(params);
            JDBCUtil.executeQuery(null);
            ResultSet rs = JDBCUtil.getResultSet();
            return rs.next() && rs.getInt("cnt") > 0;
        } catch (SQLException e) {
            throw new RuntimeException("检查客户护理项目是否存在失败", e);
        } finally {
            JDBCUtil.close();
        }
    }

    @Override
    public int batchInsert(List<CustomerNurseItem> items) {
        if (items == null || items.isEmpty()) {
            return 0;
        }
        try {
            JDBCUtil.initConnection();
            JDBCUtil.getConnection().setAutoCommit(false);

            String sql = "INSERT INTO customernurseitem " + "(item_id, custormer_id, level_id, nurse_number, is_deleted, buy_time, maturity_time) " + "VALUES (?, ?, ?, ?, ?, ?, ?)";

            int total = 0;
            for (CustomerNurseItem item : items) {
                JDBCUtil.initPreparedStatement(sql);
                List<Object> p = new ArrayList<>();
                p.add(item.getItemId());
                p.add(item.getCustomerId());
                p.add(item.getLevelId());
                p.add(item.getNurseNumber());
                p.add(Common.SHOWN);
                p.add(item.getBuyTime());
                p.add(item.getMaturityTime());
                JDBCUtil.initPreparedSql(p);
                int rows = JDBCUtil.executeUpdate(null);
                if (rows > 0) {
                    total += rows;
                }
            }
            JDBCUtil.getConnection().commit();
            return total;
        } catch (Exception e) {
            try {
                JDBCUtil.getConnection().rollback();
            } catch (SQLException rollbackError) {
                System.out.println("数据库撤销操作失败：" + rollbackError.getMessage());
            }

            throw new RuntimeException("批量添加客户护理项目失败：" + e.getMessage(), e);
        } finally {
            JDBCUtil.close();
        }
    }

    @Override
    public int insert(CustomerNurseItem item) {
        try {
            JDBCUtil.initConnection();
            String sql = "INSERT INTO customernurseitem " + "(item_id, custormer_id, level_id, nurse_number, is_deleted, buy_time, maturity_time) " + "VALUES (?, ?, ?, ?, ?, ?, ?)";
            JDBCUtil.initPreparedStatement(sql);
            List<Object> p = new ArrayList<>();
            p.add(item.getItemId());
            p.add(item.getCustomerId());
            p.add(item.getLevelId());
            p.add(item.getNurseNumber());
            p.add(Common.SHOWN);
            p.add(item.getBuyTime());
            p.add(item.getMaturityTime());
            JDBCUtil.initPreparedSql(p);
            int rows = JDBCUtil.executeUpdate(null);
            return rows > 0 ? JDBCUtil.getLastInsertId() : -1;
        } catch (Exception e) {
            throw new RuntimeException("购买护理项目失败：" + e.getMessage(), e);
        } finally {
            JDBCUtil.close();
        }
    }

    @Override
    public int renew(Integer id, Integer addNumber, Date maturityTime) {
        try {
            JDBCUtil.initConnection();
            // 总数量=原有数量+新增数量
            String sql = "UPDATE customernurseitem " + "SET nurse_number = nurse_number + ?, maturity_time = ? " + "WHERE id = ? AND is_deleted = ?";
            JDBCUtil.initPreparedStatement(sql);
            List<Object> p = new ArrayList<>();
            p.add(addNumber);
            p.add(maturityTime);
            p.add(id);
            p.add(Common.SHOWN);
            JDBCUtil.initPreparedSql(p);
            return JDBCUtil.executeUpdate(null);
        } catch (Exception e) {
            throw new RuntimeException("护理项目续费失败", e);
        } finally {
            JDBCUtil.close();
        }
    }

    @Override
    public int logicalDelete(Integer id) {
        try {
            JDBCUtil.initConnection();
            String sql = "UPDATE customernurseitem SET is_deleted = ? WHERE id = ?";
            JDBCUtil.initPreparedStatement(sql);
            List<Object> p = new ArrayList<>();
            p.add(Common.HIDDEN);
            p.add(id);
            JDBCUtil.initPreparedSql(p);
            return JDBCUtil.executeUpdate(null);
        } catch (Exception e) {
            throw new RuntimeException("移除客户护理项目失败", e);
        } finally {
            JDBCUtil.close();
        }
    }

    @Override
    public int logicalDeleteByCustomerAndLevel(Integer customerId, Integer levelId) {
        try {
            JDBCUtil.initConnection();
            String sql = "UPDATE customernurseitem SET is_deleted = ? " + "WHERE custormer_id = ? AND level_id = ? AND is_deleted = ?";
            JDBCUtil.initPreparedStatement(sql);
            List<Object> p = new ArrayList<>();
            p.add(Common.HIDDEN);
            p.add(customerId);
            p.add(levelId);
            p.add(Common.SHOWN);
            JDBCUtil.initPreparedSql(p);
            return JDBCUtil.executeUpdate(null);
        } catch (Exception e) {
            throw new RuntimeException("级联移除客户护理项目失败", e);
        } finally {
            JDBCUtil.close();
        }
    }

    private List<CustomerNurseItem> mapList(ResultSet rs) throws SQLException {
        List<CustomerNurseItem> list = new ArrayList<>();
        while (rs.next()) {
            CustomerNurseItem item = new CustomerNurseItem();
            item.setId(rs.getInt("id"));
            item.setItemId(rs.getInt("item_id"));
            item.setCustomerId(rs.getString("customer_id") == null ? null : Integer.parseInt(rs.getString("customer_id")));
            item.setLevelId(rs.getString("level_id") == null ? null : Integer.parseInt(rs.getString("level_id")));
            item.setNurseNumber(rs.getString("nurse_number") == null ? null : Integer.parseInt(rs.getString("nurse_number")));
            item.setIsDeleted(rs.getString("is_deleted") == null ? null : Integer.parseInt(rs.getString("is_deleted")));
            item.setBuyTime(rs.getDate("buy_time"));
            item.setMaturityTime(rs.getDate("maturity_time"));

            item.setSerialNumber(rs.getString("serial_number"));
            item.setNursingName(rs.getString("nursing_name"));
            item.setServicePrice(rs.getString("service_price"));
            item.setExecutionCycle(rs.getString("execution_cycle"));
            item.setExecutionTimes(rs.getString("execution_times"));
            item.setItemStatus(rs.getString("item_status") == null ? null : Integer.parseInt(rs.getString("item_status")));
            item.setCustomerName(rs.getString("customer_name"));

            list.add(item);
        }
        return list;
    }

}
