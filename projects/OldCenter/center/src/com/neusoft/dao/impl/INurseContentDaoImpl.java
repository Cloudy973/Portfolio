package com.neusoft.dao.impl;

import com.neusoft.common.Common;
import com.neusoft.dao.INurseContentDao;
import com.neusoft.entity.NurseContent;
import com.neusoft.util.JDBCUtil;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class INurseContentDaoImpl implements INurseContentDao {

    @Override
    public List<NurseContent> queryNurseContents(Integer status, String nursingName) {
        List<NurseContent> list = new ArrayList<>();
        try {
            JDBCUtil.initConnection();
            String sql = "SELECT * FROM nursecontent WHERE is_deleted = 0";
            List<Object> params = new ArrayList<>();

            //默认查询启用状态
            int queryStatus = (status != null) ? status : 1;
            sql = sql + " AND status = ?";
            params.add(queryStatus);
            //可以按编号或者名字搜索
            if (nursingName != null && !nursingName.trim().isEmpty()) {
                sql = sql + " AND (nursing_name LIKE ? OR serial_number LIKE ?)";
                String kw = "%" + nursingName.trim() + "%";
                params.add(kw);
                params.add(kw);
            }

            JDBCUtil.initPreparedStatement(sql);
            if (!params.isEmpty()) {
                JDBCUtil.initPreparedSql(params);
            }
            JDBCUtil.executeQuery(null);
            ResultSet rs = JDBCUtil.getResultSet();

            while (rs.next()) {
                list.add(mapResultSetToContent(rs));
            }
        } catch (Exception e) {
            throw new RuntimeException("查询护理项目列表失败", e);
        } finally {
            JDBCUtil.close();
        }
        return list;
    }

    @Override
    public int addNurseContent(NurseContent content) {
        try {
            JDBCUtil.initConnection();
            String sql = "INSERT INTO nursecontent (serial_number, nursing_name, service_price, message, status, execution_cycle, execution_times, is_deleted) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?, 0)";
            JDBCUtil.initPreparedStatement(sql);
            List<Object> params = new ArrayList<>();
            params.add(content.getSerialNumber());
            params.add(content.getNursingName());
            params.add(content.getServicePrice());
            params.add(content.getMessage());
            params.add(content.getStatus());
            params.add(content.getExecutionCycle());
            params.add(content.getExecutionTimes());
            JDBCUtil.initPreparedSql(params);
            return JDBCUtil.executeUpdate(null);
        } catch (Exception e) {
            throw new RuntimeException("添加护理项目失败", e);
        } finally {
            JDBCUtil.close();
        }
    }

    @Override
    public int updateNurseContent(NurseContent content) {
        try {
            JDBCUtil.initConnection();

            //更新护理项目基本信息
            String sql = "UPDATE nursecontent SET serial_number = ?, nursing_name = ?, service_price = ?, message = ?, status = ?, execution_cycle = ?, execution_times = ? WHERE id = ?";
            JDBCUtil.initPreparedStatement(sql);
            List<Object> params = new ArrayList<>();
            params.add(content.getSerialNumber());
            params.add(content.getNursingName());
            params.add(content.getServicePrice());
            params.add(content.getMessage());
            params.add(content.getStatus());
            params.add(content.getExecutionCycle());
            params.add(content.getExecutionTimes());
            params.add(content.getId());
            JDBCUtil.initPreparedSql(params);
            int rows = JDBCUtil.executeUpdate(null);

            //状态修改为停用时 剔除护理级别项目列表中的对应记录
            if (content.getStatus() != null && content.getStatus() == 2) {
                String deleteLinkSql = "DELETE FROM nurselevelitem WHERE item_id = ?";
                JDBCUtil.initPreparedStatement(deleteLinkSql);
                List<Object> deleteParams = new ArrayList<>();
                deleteParams.add(content.getId());
                JDBCUtil.initPreparedSql(deleteParams);
                JDBCUtil.executeUpdate(null);
            }

            return rows;
        } catch (Exception e) {
            throw new RuntimeException("修改护理项目失败", e);
        } finally {
            JDBCUtil.close();
        }
    }

    @Override
    public int logicalDeleteNurseContent(Integer id) {
        try {
            JDBCUtil.initConnection();

            //逻辑删除前检查并剔除护理级别项目列表中的关联记录
            String deleteLinkSql = "DELETE FROM nurselevelitem WHERE item_id = ?";
            JDBCUtil.initPreparedStatement(deleteLinkSql);
            List<Object> deleteParams = new ArrayList<>();
            deleteParams.add(id);
            JDBCUtil.initPreparedSql(deleteParams);
            JDBCUtil.executeUpdate(null);

            //逻辑删除
            String updateSql = "UPDATE nursecontent SET is_deleted = 1 WHERE id = ?";
            JDBCUtil.initPreparedStatement(updateSql);
            List<Object> updateParams = new ArrayList<>();
            updateParams.add(id);
            JDBCUtil.initPreparedSql(updateParams);
            return JDBCUtil.executeUpdate(null);

        } catch (Exception e) {
            throw new RuntimeException("逻辑删除护理项目失败", e);
        } finally {
            JDBCUtil.close();
        }
    }

    @Override
    public NurseContent getContentById(Integer id) {
        try {
            JDBCUtil.initConnection();
            String sql = "SELECT * FROM nursecontent WHERE id = ?";
            JDBCUtil.initPreparedStatement(sql);
            List<Object> params = new ArrayList<>();
            params.add(id);
            JDBCUtil.initPreparedSql(params);
            JDBCUtil.executeQuery(null);

            ResultSet rs = JDBCUtil.getResultSet();
            return rs.next() ? mapResultSetToContent(rs) : null;
        } catch (Exception e) {
            throw new RuntimeException("按ID查询护理项目失败", e);
        } finally {
            JDBCUtil.close();
        }
    }

    @Override
    public List<NurseContent> getAllEnabledContents() {
        List<NurseContent> list = new ArrayList<>();
        try {
            JDBCUtil.initConnection();
            String sql = "SELECT * FROM nursecontent "
                    + "WHERE status = ? AND is_deleted = 0 ORDER BY id";
            JDBCUtil.initPreparedStatement(sql);
            List<Object> params = new ArrayList<>();
            params.add(Common.STATUS_ENABLED);
            JDBCUtil.initPreparedSql(params);
            JDBCUtil.executeQuery(null);

            ResultSet rs = JDBCUtil.getResultSet();
            while (rs.next()) {
                list.add(mapResultSetToContent(rs));
            }
        } catch (Exception e) {
            throw new RuntimeException("查询全部启用护理项目失败", e);
        } finally {
            JDBCUtil.close();
        }
        return list;
    }

    private NurseContent mapResultSetToContent(ResultSet rs) throws SQLException {
        NurseContent content = new NurseContent();
        content.setId(rs.getInt("id"));
        content.setSerialNumber(rs.getString("serial_number"));
        content.setNursingName(rs.getString("nursing_name"));
        content.setServicePrice(rs.getString("service_price"));
        content.setMessage(rs.getString("message"));
        content.setStatus(rs.getInt("status"));
        content.setExecutionCycle(rs.getString("execution_cycle"));
        content.setExecutionTimes(rs.getString("execution_times"));
        content.setIsDeleted(rs.getInt("is_deleted"));
        return content;
    }
}
