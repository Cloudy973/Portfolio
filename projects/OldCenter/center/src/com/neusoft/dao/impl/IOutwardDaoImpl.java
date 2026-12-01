package com.neusoft.dao.impl;

import com.neusoft.common.Common;
import com.neusoft.dao.IOutwardDao;
import com.neusoft.entity.Outward;
import com.neusoft.util.JDBCUtil;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class IOutwardDaoImpl implements IOutwardDao {

    @Override
    public List<Outward> getAllOutwards() {
        List<Outward> list = new ArrayList<>();
        try {
            JDBCUtil.initConnection();
            String sql = "SELECT o.*, c.customer_name FROM outward o " + "JOIN customer c ON o.customer_id = c.id " + "WHERE o.is_deleted = 0";
            JDBCUtil.initPreparedStatement(sql);
            JDBCUtil.executeQuery(null);
            ResultSet rs = JDBCUtil.getResultSet();

            while (rs.next()) {
                list.add(mapResultSetToOutward(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("查询外出登记列表失败", e);
        } finally {
            JDBCUtil.close();
        }
        return list;
    }

    @Override
    public List<Outward> getOutwardsByCustomerName(String customerName) {
        List<Outward> list = new ArrayList<>();
        try {
            JDBCUtil.initConnection();
            String sql = "SELECT o.*, c.customer_name FROM outward o " + "JOIN customer c ON o.customer_id = c.id " + "WHERE c.customer_name LIKE ? AND o.is_deleted = 0";

            JDBCUtil.initPreparedStatement(sql);
            List<Object> params = new ArrayList<>();
            params.add("%" + customerName + "%");
            JDBCUtil.initPreparedSql(params);

            JDBCUtil.executeQuery(null);
            ResultSet rs = JDBCUtil.getResultSet();

            while (rs.next()) {
                list.add(mapResultSetToOutward(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("根据客户姓名模糊查询外出登记失败", e);
        } finally {
            JDBCUtil.close();
        }
        return list;
    }

    @Override
    public int auditOutward(Integer id, Integer auditStatus, String auditPerson) {
        try {
            JDBCUtil.initConnection();
            JDBCUtil.getConnection().setAutoCommit(false); // 开启事务

            // 1. 查询当前外出申请对应的 customer_id
            String selectSql = "SELECT customer_id FROM outward WHERE id = ? AND is_deleted = 0";
            JDBCUtil.initPreparedStatement(selectSql);
            List<Object> p1 = new ArrayList<>();
            p1.add(id);
            JDBCUtil.initPreparedSql(p1);
            JDBCUtil.executeQuery(null);
            ResultSet rs = JDBCUtil.getResultSet();

            Integer customerId = null;
            if (rs.next()) {
                customerId = rs.getInt("customer_id");
            } else {
                throw new RuntimeException("审核失败：该外出申请不存在");
            }

            // 2. 更新外出申请状态、审批人、审批时间(NOW())
            String updateOutwardSql = "UPDATE outward SET auditstatus = ?, auditperson = ?, audittime = NOW() WHERE id = ?";
            JDBCUtil.initPreparedStatement(updateOutwardSql);
            List<Object> p2 = new ArrayList<>();
            p2.add(auditStatus); // 0-已提交 1-同意 2-拒绝
            p2.add(auditPerson);
            p2.add(id);
            JDBCUtil.initPreparedSql(p2);
            int rows = JDBCUtil.executeUpdate(null);

            // 3. 如果审核通过（同意），修改当前客户正在使用的床位状态为「外出」
            //    需求附录：审核通过时需要修改当前客户正在使用的床位状态为“外出”
            if (Common.AUDIT_AGREE.equals(auditStatus)) {
                // 3.1 获取客户当前绑定的 bed_id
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

                // 3.2 将床位状态修改为 外出（文档口径：3=外出）
                if (bedId != null && bedId > 0) {
                    String updateBedSql = "UPDATE bed SET bed_status = ? WHERE id = ?";
                    JDBCUtil.initPreparedStatement(updateBedSql);
                    List<Object> p4 = new ArrayList<>();
                    p4.add(Common.BED_STATUS_OUT);
                    p4.add(bedId);
                    JDBCUtil.initPreparedSql(p4);
                    JDBCUtil.executeUpdate(null);
                }
            }

            JDBCUtil.getConnection().commit(); // 提交事务
            return rows;

        } catch (Exception e) {
            try {
                JDBCUtil.getConnection().rollback();
            } catch (SQLException rollbackError) {
                System.out.println("数据库撤销操作失败：" + rollbackError.getMessage());
            }

            throw new RuntimeException("外出审核处理失败: " + e.getMessage(), e);
        } finally {
            JDBCUtil.close();
        }
    }

    @Override
    public int addOutward(Outward outward) {
        try {
            JDBCUtil.initConnection();
            // 审批状态默认已提交0
            String sql = "INSERT INTO outward " + "(remarks, is_deleted, customer_id, outgoingreason, outgoingtime, " + "expectedreturntime, actualreturntime, escorted, relation, escortedtel, " + "auditstatus, auditperson, audittime) " + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
            JDBCUtil.initPreparedStatement(sql);
            List<Object> p = new ArrayList<>();
            p.add(outward.getRemarks());
            p.add(Common.SHOWN);
            p.add(outward.getCustomerId());
            p.add(outward.getOutgoingreason());
            p.add(outward.getOutgoingtime());
            p.add(outward.getExpectedreturntime());
            p.add(outward.getActualreturntime());
            p.add(outward.getEscorted());
            p.add(outward.getRelation());
            p.add(outward.getEscortedtel());
            p.add(outward.getAuditstatus());
            p.add(outward.getAuditperson());
            p.add(outward.getAudittime());
            JDBCUtil.initPreparedSql(p);
            int rows = JDBCUtil.executeUpdate(null);
            return rows > 0 ? JDBCUtil.getLastInsertId() : -1;
        } catch (Exception e) {
            throw new RuntimeException("新增外出申请失败：" + e.getMessage(), e);
        } finally {
            JDBCUtil.close();
        }
    }

    @Override
    public Outward getOutwardById(Integer id) {
        try {
            JDBCUtil.initConnection();
            String sql = "SELECT o.*, c.customer_name FROM outward o " + "LEFT JOIN customer c ON o.customer_id = c.id WHERE o.id = ?";
            JDBCUtil.initPreparedStatement(sql);
            List<Object> p = new ArrayList<>();
            p.add(id);
            JDBCUtil.initPreparedSql(p);
            JDBCUtil.executeQuery(null);
            ResultSet rs = JDBCUtil.getResultSet();
            return rs.next() ? mapResultSetToOutward(rs) : null;
        } catch (SQLException e) {
            throw new RuntimeException("按ID查询外出登记失败", e);
        } finally {
            JDBCUtil.close();
        }
    }

    @Override
    public List<Outward> getOutwardsBySteward(Integer stewardId, String customerName) {
        List<Outward> list = new ArrayList<>();
        try {
            JDBCUtil.initConnection();
            // 只查该管家所服务客户的申请
            String sql = "SELECT o.*, c.customer_name FROM outward o " + "JOIN customer c ON o.customer_id = c.id " + "WHERE o.is_deleted = ? AND c.user_id = ? ";
            List<Object> params = new ArrayList<>();
            params.add(Common.SHOWN);
            params.add(stewardId);

            if (customerName != null && !customerName.trim().isEmpty()) {
                sql = sql + "AND c.customer_name LIKE ? ";
                params.add("%" + customerName.trim() + "%");
            }
            sql = sql + "ORDER BY o.id DESC";

            JDBCUtil.initPreparedStatement(sql);
            JDBCUtil.initPreparedSql(params);
            JDBCUtil.executeQuery(null);

            ResultSet rs = JDBCUtil.getResultSet();
            while (rs.next()) {
                list.add(mapResultSetToOutward(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("查询该管家客户的外出申请失败", e);
        } finally {
            JDBCUtil.close();
        }
        return list;
    }

    @Override
    public int registerReturn(Integer outwardId, Date actualReturnTime) {
        try {
            JDBCUtil.initConnection();
            JDBCUtil.getConnection().setAutoCommit(false);

            JDBCUtil.initPreparedStatement("SELECT customer_id FROM outward WHERE id = ? AND is_deleted = ?");
            List<Object> p1 = new ArrayList<>();
            p1.add(outwardId);
            p1.add(Common.SHOWN);
            JDBCUtil.initPreparedSql(p1);
            JDBCUtil.executeQuery(null);
            ResultSet rs = JDBCUtil.getResultSet();

            if (!rs.next()) {
                throw new RuntimeException("该外出申请不存在");
            }
            int customerId = rs.getInt("customer_id");

            // 登记实际回院时间
            JDBCUtil.initPreparedStatement("UPDATE outward SET actualreturntime = ? WHERE id = ?");
            List<Object> p2 = new ArrayList<>();
            p2.add(actualReturnTime);
            p2.add(outwardId);
            JDBCUtil.initPreparedSql(p2);
            int rows = JDBCUtil.executeUpdate(null);

            // 老人回院后，床位状态由外出恢复为有人
            JDBCUtil.initPreparedStatement("SELECT bed_id FROM customer WHERE id = ?");
            List<Object> p3 = new ArrayList<>();
            p3.add(customerId);
            JDBCUtil.initPreparedSql(p3);
            JDBCUtil.executeQuery(null);
            ResultSet bedRs = JDBCUtil.getResultSet();
            Integer bedId = null;
            if (bedRs.next()) {
                bedId = bedRs.getInt("bed_id");
            }

            if (bedId != null && bedId > 0) {
                JDBCUtil.initPreparedStatement("UPDATE bed SET bed_status = ? WHERE id = ? AND bed_status = ?");
                List<Object> p4 = new ArrayList<>();
                p4.add(Common.BED_STATUS_OCCUPIED);
                p4.add(bedId);
                p4.add(Common.BED_STATUS_OUT);
                JDBCUtil.initPreparedSql(p4);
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

            throw new RuntimeException("登记回院时间失败：" + e.getMessage(), e);
        } finally {
            JDBCUtil.close();
        }
    }

    private Outward mapResultSetToOutward(ResultSet rs) throws SQLException {
        Outward outward = new Outward();
        outward.setId(rs.getInt("id"));
        outward.setRemarks(rs.getString("remarks"));
        outward.setIsDeleted(rs.getInt("is_deleted"));
        outward.setCustomerId(rs.getInt("customer_id"));
        outward.setOutgoingreason(rs.getString("outgoingreason"));
        outward.setOutgoingtime(rs.getDate("outgoingtime"));
        outward.setExpectedreturntime(rs.getDate("expectedreturntime"));
        outward.setActualreturntime(rs.getDate("actualreturntime"));
        outward.setEscorted(rs.getString("escorted"));
        outward.setRelation(rs.getString("relation"));
        outward.setEscortedtel(rs.getString("escortedtel"));
        outward.setAuditstatus(rs.getInt("auditstatus"));
        outward.setAuditperson(rs.getString("auditperson"));
        outward.setAudittime(rs.getDate("audittime"));
        outward.setCustomerName(rs.getString("customer_name"));
        return outward;
    }

}
