package com.neusoft.dao.impl;

import com.neusoft.common.Common;
import com.neusoft.dao.INurseRecordDao;
import com.neusoft.entity.NurseRecord;
import com.neusoft.util.JDBCUtil;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class INurseRecordDaoImpl implements INurseRecordDao {

    private static final String BASE_SELECT = "SELECT nr.*, c.customer_name, nc.nursing_name, nc.serial_number, " + "u.nickname AS user_name " + "FROM nurserecord nr " + "LEFT JOIN customer c ON nr.customer_id = c.id " + "LEFT JOIN nursecontent nc ON nr.item_id = nc.id " + "LEFT JOIN user u ON nr.user_id = u.id ";

    @Override
    public List<NurseRecord> query(Integer customerId, Integer itemId, Integer userId, Integer isDeleted) {
        List<NurseRecord> list = new ArrayList<>();
        try {
            JDBCUtil.initConnection();

            String sql = BASE_SELECT + "WHERE nr.is_deleted = ? ";
            List<Object> params = new ArrayList<>();
            params.add(isDeleted == null ? Common.SHOWN : isDeleted);

            if (customerId != null) {
                sql = sql + "AND nr.customer_id = ? ";
                params.add(customerId);
            }
            if (itemId != null) {
                sql = sql + "AND nr.item_id = ? ";
                params.add(itemId);
            }
            if (userId != null) {
                sql = sql + "AND nr.user_id = ? ";
                params.add(userId);
            }
            sql = sql + "ORDER BY nr.nursing_time DESC, nr.id DESC";

            JDBCUtil.initPreparedStatement(sql);
            JDBCUtil.initPreparedSql(params);
            JDBCUtil.executeQuery(null);
            return mapList(JDBCUtil.getResultSet());
        } catch (SQLException e) {
            throw new RuntimeException("查询护理记录失败", e);
        } finally {
            JDBCUtil.close();
        }
    }

    @Override
    public int insertAndDeduct(NurseRecord record) {
        try {
            JDBCUtil.initConnection();
            JDBCUtil.getConnection().setAutoCommit(false); // 开启事务

            int count = (record.getNursingCount() == null || record.getNursingCount() <= 0) ? 1 : record.getNursingCount();

            // 客户该项目剩余可用数量是否足够
            JDBCUtil.initPreparedStatement("SELECT nurse_number FROM customernurseitem " + "WHERE custormer_id = ? AND item_id = ? AND is_deleted = ? " + "ORDER BY id LIMIT 1");
            List<Object> p1 = new ArrayList<>();
            p1.add(record.getCustomerId());
            p1.add(record.getItemId());
            p1.add(Common.SHOWN);
            JDBCUtil.initPreparedSql(p1);
            JDBCUtil.executeQuery(null);
            ResultSet rs = JDBCUtil.getResultSet();

            if (!rs.next()) {
                throw new RuntimeException("该客户未购买此护理项目，无法录入护理记录");
            }
            int available = rs.getInt("nurse_number");
            if (available < count) {
                throw new RuntimeException("客户该项目剩余数量不足（剩余 " + available + "，本次需要 " + count + "），请先续费");
            }

            // 写入护理记录
            String insertSql = "INSERT INTO nurserecord " + "(is_deleted, customer_id, item_id, nursing_time, nursing_content, nursing_count, user_id) " + "VALUES (?, ?, ?, ?, ?, ?, ?)";
            JDBCUtil.initPreparedStatement(insertSql);
            List<Object> p2 = new ArrayList<>();
            p2.add(Common.SHOWN);
            p2.add(record.getCustomerId());
            p2.add(record.getItemId());
            p2.add(record.getNursingTime());
            p2.add(record.getNursingContent());
            p2.add(count);
            p2.add(record.getUserId());
            JDBCUtil.initPreparedSql(p2);

            int rows = JDBCUtil.executeUpdate(null);
            if (rows <= 0) {
                throw new RuntimeException("护理记录写入失败");
            }
            int newId = JDBCUtil.getLastInsertId();

            // 同步扣减客户该项目的护理数量
            // 生成护理记录会同时更新客户该项目的护理数量
            String deductSql = "UPDATE customernurseitem SET nurse_number = nurse_number - ? " + "WHERE custormer_id = ? AND item_id = ? AND is_deleted = ? AND nurse_number >= ?";
            JDBCUtil.initPreparedStatement(deductSql);
            List<Object> p3 = new ArrayList<>();
            p3.add(count);
            p3.add(record.getCustomerId());
            p3.add(record.getItemId());
            p3.add(Common.SHOWN);
            p3.add(count);
            JDBCUtil.initPreparedSql(p3);
            int deductRows = JDBCUtil.executeUpdate(null);

            if (deductRows <= 0) {
                throw new RuntimeException("扣减客户护理数量失败，明细可能已被移除");
            }

            JDBCUtil.getConnection().commit();
            return newId;

        } catch (Exception e) {
            try {
                JDBCUtil.getConnection().rollback();
            } catch (SQLException rollbackError) {
                System.out.println("数据库撤销操作失败：" + rollbackError.getMessage());
            }

            throw new RuntimeException("录入护理记录失败：" + e.getMessage(), e);
        } finally {
            JDBCUtil.close();
        }
    }

    @Override
    public int logicalDelete(Integer id) {
        try {
            JDBCUtil.initConnection();
            String sql = "UPDATE nurserecord SET is_deleted = ? WHERE id = ?";
            JDBCUtil.initPreparedStatement(sql);
            List<Object> p = new ArrayList<>();
            p.add(Common.HIDDEN);
            p.add(id);
            JDBCUtil.initPreparedSql(p);
            return JDBCUtil.executeUpdate(null);
        } catch (Exception e) {
            throw new RuntimeException("移除护理记录失败", e);
        } finally {
            JDBCUtil.close();
        }
    }

    @Override
    public int getAvailableNumber(Integer customerId, Integer itemId) {
        try {
            JDBCUtil.initConnection();
            String sql = "SELECT nurse_number FROM customernurseitem " + "WHERE custormer_id = ? AND item_id = ? AND is_deleted = ? ORDER BY id LIMIT 1";
            JDBCUtil.initPreparedStatement(sql);
            List<Object> p = new ArrayList<>();
            p.add(customerId);
            p.add(itemId);
            p.add(Common.SHOWN);
            JDBCUtil.initPreparedSql(p);
            JDBCUtil.executeQuery(null);
            ResultSet rs = JDBCUtil.getResultSet();
            return rs.next() ? rs.getInt("nurse_number") : 0;
        } catch (SQLException e) {
            throw new RuntimeException("查询可用护理数量失败", e);
        } finally {
            JDBCUtil.close();
        }
    }

    @Override
    public int countByCustomerAndPeriod(Integer customerId, Date from, Date to) {
        try {
            JDBCUtil.initConnection();
            String sql = "SELECT COUNT(*) AS cnt FROM nurserecord " + "WHERE customer_id = ? AND is_deleted = ? " + "AND nursing_time >= ? AND nursing_time <= ?";
            JDBCUtil.initPreparedStatement(sql);
            List<Object> p = new ArrayList<>();
            p.add(customerId);
            p.add(Common.SHOWN);
            p.add(from);
            p.add(to);
            JDBCUtil.initPreparedSql(p);
            JDBCUtil.executeQuery(null);
            ResultSet rs = JDBCUtil.getResultSet();
            return rs.next() ? rs.getInt("cnt") : 0;
        } catch (SQLException e) {
            throw new RuntimeException("统计护理记录失败", e);
        } finally {
            JDBCUtil.close();
        }
    }

    private List<NurseRecord> mapList(ResultSet rs) throws SQLException {
        List<NurseRecord> list = new ArrayList<>();
        while (rs.next()) {
            NurseRecord r = new NurseRecord();
            r.setId(rs.getInt("id"));
            r.setIsDeleted(rs.getString("is_deleted") == null ? null : Integer.parseInt(rs.getString("is_deleted")));
            r.setCustomerId(rs.getString("customer_id") == null ? null : Integer.parseInt(rs.getString("customer_id")));
            r.setItemId(rs.getString("item_id") == null ? null : Integer.parseInt(rs.getString("item_id")));
            r.setNursingTime(rs.getTimestamp("nursing_time"));
            r.setNursingContent(rs.getString("nursing_content"));
            r.setNursingCount(rs.getString("nursing_count") == null ? null : Integer.parseInt(rs.getString("nursing_count")));
            r.setUserId(rs.getString("user_id") == null ? null : Integer.parseInt(rs.getString("user_id")));

            r.setCustomerName(rs.getString("customer_name"));
            r.setNursingName(rs.getString("nursing_name"));
            r.setSerialNumber(rs.getString("serial_number"));
            r.setUserName(rs.getString("user_name"));
            list.add(r);
        }
        return list;
    }

}
