package com.neusoft.dao.impl;

import com.neusoft.common.Common;
import com.neusoft.dao.IBackdownDao;
import com.neusoft.entity.Backdown;
import com.neusoft.util.JDBCUtil;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class IBackdownDaoImpl implements IBackdownDao {

    @Override
    public List<Backdown> getAllBackdowns() {
        List<Backdown> list = new ArrayList<>();
        try {
            JDBCUtil.initConnection();
            String sql = "SELECT b.*, c.customer_name FROM backdown b " + "JOIN customer c ON b.customer_id = c.id " + "WHERE b.is_deleted = 0";
            JDBCUtil.initPreparedStatement(sql);
            JDBCUtil.executeQuery(null);
            ResultSet rs = JDBCUtil.getResultSet();

            while (rs.next()) {
                Backdown backdown = mapResultSetToBackdown(rs);
                list.add(backdown);
            }
        } catch (SQLException e) {
            throw new RuntimeException("查询退住登记列表失败", e);
        } finally {
            JDBCUtil.close();
        }
        return list;
    }

    @Override
    public List<Backdown> getBackdownsByCustomerName(String customerName) {
        List<Backdown> list = new ArrayList<>();
        try {
            JDBCUtil.initConnection();
            // 根据客户名字进行模糊查询
            String sql = "SELECT b.*, c.customer_name FROM backdown b " + "JOIN customer c ON b.customer_id = c.id " + "WHERE c.customer_name LIKE ? AND b.is_deleted = 0";

            JDBCUtil.initPreparedStatement(sql);
            List<Object> params = new ArrayList<>();
            params.add("%" + customerName + "%");
            JDBCUtil.initPreparedSql(params);

            JDBCUtil.executeQuery(null);
            ResultSet rs = JDBCUtil.getResultSet();

            while (rs.next()) {
                Backdown backdown = mapResultSetToBackdown(rs);
                list.add(backdown);
            }
        } catch (SQLException e) {
            throw new RuntimeException("根据客户姓名模糊查询退住登记失败", e);
        } finally {
            JDBCUtil.close();
        }
        return list;
    }

    @Override
    public int auditBackdown(Integer id, Integer auditStatus, String auditPerson) {
        try {
            JDBCUtil.initConnection();
            JDBCUtil.getConnection().setAutoCommit(false);

            String selectSql = "SELECT customer_id, retreattype FROM backdown WHERE id = ? AND is_deleted = 0";
            JDBCUtil.initPreparedStatement(selectSql);
            List<Object> p1 = new ArrayList<>();
            p1.add(id);
            JDBCUtil.initPreparedSql(p1);
            JDBCUtil.executeQuery(null);
            ResultSet rs = JDBCUtil.getResultSet();

            Integer customerId = null;
            Integer retreatType = null;
            if (rs.next()) {
                customerId = rs.getInt("customer_id");
                retreatType = rs.getInt("retreattype"); // 0正常退住 1死亡退住 2保留床位
            } else {
                throw new RuntimeException("审核失败：该退住申请记录不存在");
            }

            // 更新退住申请的审批状态 审批人 审批时间
            String updateBackdownSql = "UPDATE backdown SET auditstatus = ?, auditperson = ?, audittime = NOW() WHERE id = ?";
            JDBCUtil.initPreparedStatement(updateBackdownSql);
            List<Object> p2 = new ArrayList<>();
            p2.add(auditStatus); // 1同意 2拒绝
            p2.add(auditPerson);
            p2.add(id);
            JDBCUtil.initPreparedSql(p2);
            int rows = JDBCUtil.executeUpdate(null);

            // 判断：如果审核通过（auditstatus == 1，同意），且退住类型是 0正常退住 1死亡退住
            if (auditStatus != null && auditStatus == 1 && (retreatType == 0 || retreatType == 1)) {

                // 查询该客户当前绑定的床位号
                String getBedSql = "SELECT bed_id FROM customer WHERE id = ?";
                JDBCUtil.initPreparedStatement(getBedSql);
                List<Object> p3 = new ArrayList<>();
                p3.add(customerId);
                JDBCUtil.initPreparedSql(p3);
                JDBCUtil.executeQuery(null);
                ResultSet bedRs = JDBCUtil.getResultSet();

                Integer bedId = null;
                if (bedRs.next()) {
                    bedId = bedRs.getInt("bed_id");
                }

                // 将客户占用的床位状态修改为空闲 1 空闲
                if (bedId != null && bedId > 0) {
                    String updateBedSql = "UPDATE bed SET bed_status = ? WHERE id = ?";
                    JDBCUtil.initPreparedStatement(updateBedSql);
                    List<Object> p4 = new ArrayList<>();
                    p4.add(Common.BED_STATUS_FREE);
                    p4.add(bedId);
                    JDBCUtil.initPreparedSql(p4);
                    JDBCUtil.executeUpdate(null);
                }

                // 将床位使用详情表中当前生效的记录设置为隐藏
                String updateBedDetailsSql = "UPDATE beddetails SET is_deleted = 1 WHERE customer_id = ? AND is_deleted = 0";
                JDBCUtil.initPreparedStatement(updateBedDetailsSql);
                List<Object> p5 = new ArrayList<>();
                p5.add(customerId);
                JDBCUtil.initPreparedSql(p5);
                JDBCUtil.executeUpdate(null);

                // 将客户表中的当前床位绑定置为0
                String clearCustomerBedSql = "UPDATE customer SET bed_id = 0 WHERE id = ?";
                JDBCUtil.initPreparedStatement(clearCustomerBedSql);
                List<Object> p6 = new ArrayList<>();
                p6.add(customerId);
                JDBCUtil.initPreparedSql(p6);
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
            throw new RuntimeException("退住审核处理失败：" + e.getMessage(), e);
        } finally {
            JDBCUtil.close();
        }
    }

    @Override
    public int addBackdown(Backdown backdown) {
        try {
            JDBCUtil.initConnection();
            String sql = "INSERT INTO backdown " + "(remarks, is_deleted, customer_id, retreattime, retreattype, " + "retreatreason, auditstatus, auditperson, audittime) " + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
            JDBCUtil.initPreparedStatement(sql);
            List<Object> p = new ArrayList<>();
            p.add(backdown.getRemarks());
            p.add(Common.SHOWN);
            p.add(backdown.getCustomerId());
            p.add(backdown.getRetreattime());
            p.add(backdown.getRetreattype());
            p.add(backdown.getRetreatreason());
            p.add(backdown.getAuditstatus());
            p.add(backdown.getAuditperson());
            p.add(backdown.getAudittime());
            JDBCUtil.initPreparedSql(p);
            int rows = JDBCUtil.executeUpdate(null);
            return rows > 0 ? JDBCUtil.getLastInsertId() : -1;
        } catch (Exception e) {
            throw new RuntimeException("新增退住申请失败：" + e.getMessage(), e);
        } finally {
            JDBCUtil.close();
        }
    }

    @Override
    public Backdown getBackdownById(Integer id) {
        try {
            JDBCUtil.initConnection();
            String sql = "SELECT b.*, c.customer_name FROM backdown b " + "LEFT JOIN customer c ON b.customer_id = c.id WHERE b.id = ?";
            JDBCUtil.initPreparedStatement(sql);
            List<Object> p = new ArrayList<>();
            p.add(id);
            JDBCUtil.initPreparedSql(p);
            JDBCUtil.executeQuery(null);
            ResultSet rs = JDBCUtil.getResultSet();
            return rs.next() ? mapResultSetToBackdown(rs) : null;
        } catch (SQLException e) {
            throw new RuntimeException("按ID查询退住登记失败", e);
        } finally {
            JDBCUtil.close();
        }
    }

    @Override
    public List<Backdown> getBackdownsBySteward(Integer stewardId, String customerName) {
        List<Backdown> list = new ArrayList<>();
        try {
            JDBCUtil.initConnection();
            // 只查该管家所服务客户的申请
            String sql = "SELECT b.*, c.customer_name FROM backdown b " + "JOIN customer c ON b.customer_id = c.id " + "WHERE b.is_deleted = ? AND c.user_id = ? ";
            List<Object> params = new ArrayList<>();
            params.add(Common.SHOWN);
            params.add(stewardId);

            if (customerName != null && !customerName.trim().isEmpty()) {
                sql = sql + "AND c.customer_name LIKE ? ";
                params.add("%" + customerName.trim() + "%");
            }
            sql = sql + "ORDER BY b.id DESC";

            JDBCUtil.initPreparedStatement(sql);
            JDBCUtil.initPreparedSql(params);
            JDBCUtil.executeQuery(null);

            ResultSet rs = JDBCUtil.getResultSet();
            while (rs.next()) {
                list.add(mapResultSetToBackdown(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("查询该管家客户的退住申请失败", e);
        } finally {
            JDBCUtil.close();
        }
        return list;
    }

    private Backdown mapResultSetToBackdown(ResultSet rs) throws SQLException {
        Backdown backdown = new Backdown();
        backdown.setId(rs.getInt("id"));
        backdown.setRemarks(rs.getString("remarks"));
        backdown.setIsDeleted(rs.getInt("is_deleted"));
        backdown.setCustomerId(rs.getInt("customer_id"));
        backdown.setRetreattime(rs.getDate("retreattime"));
        backdown.setRetreattype(rs.getInt("retreattype"));
        backdown.setRetreatreason(rs.getString("retreatreason"));
        backdown.setAuditstatus(rs.getInt("auditstatus"));
        backdown.setAuditperson(rs.getString("auditperson"));
        backdown.setAudittime(rs.getDate("audittime"));
        try {
            backdown.setCustomerName(rs.getString("customer_name"));
        } catch (SQLException ignored) {
        }

        return backdown;
    }

}
