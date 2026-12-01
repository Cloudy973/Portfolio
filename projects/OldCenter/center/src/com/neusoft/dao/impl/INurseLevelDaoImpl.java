package com.neusoft.dao.impl;

import com.neusoft.dao.INurseLevelDao;
import com.neusoft.entity.NurseContent;
import com.neusoft.entity.NurseLevel;
import com.neusoft.util.JDBCUtil;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class INurseLevelDaoImpl implements INurseLevelDao {

    @Override
    public List<NurseLevel> getNurseLevelsByStatus(Integer levelStatus) {
        List<NurseLevel> list = new ArrayList<>();
        try {
            JDBCUtil.initConnection();
            String sql = "SELECT * FROM nurselevel WHERE is_deleted = 0";
            List<Object> params = new ArrayList<>();

            if (levelStatus != null) {
                sql = sql + " AND level_status = ?";
                params.add(levelStatus);
            }

            JDBCUtil.initPreparedStatement(sql);
            if (!params.isEmpty()) {
                JDBCUtil.initPreparedSql(params);
            }
            JDBCUtil.executeQuery(null);
            ResultSet rs = JDBCUtil.getResultSet();

            while (rs.next()) {
                NurseLevel level = new NurseLevel();
                level.setId(rs.getInt("id"));
                level.setLevelName(rs.getString("level_name"));
                level.setLevelStatus(rs.getInt("level_status"));
                level.setIsDeleted(rs.getInt("is_deleted"));
                list.add(level);
            }
        } catch (SQLException e) {
            throw new RuntimeException("查询护理级别列表失败", e);
        } finally {
            JDBCUtil.close();
        }
        return list;
    }

    @Override
    public int updateNurseLevelStatus(Integer id, Integer levelStatus) {
        try {
            JDBCUtil.initConnection();
            String sql = "UPDATE nurselevel SET level_status = ? WHERE id = ?";
            JDBCUtil.initPreparedStatement(sql);
            List<Object> params = new ArrayList<>();
            params.add(levelStatus);
            params.add(id);
            JDBCUtil.initPreparedSql(params);
            return JDBCUtil.executeUpdate(null);
        } catch (Exception e) {
            throw new RuntimeException("修改护理级别状态失败", e);
        } finally {
            JDBCUtil.close();
        }
    }

    @Override
    public int addNurseLevel(String levelName, Integer levelStatus) {
        try {
            JDBCUtil.initConnection();
            String sql = "INSERT INTO nurselevel (level_name, level_status, is_deleted) VALUES (?, ?, 0)";
            JDBCUtil.initPreparedStatement(sql);
            List<Object> params = new ArrayList<>();
            params.add(levelName);
            params.add(levelStatus);
            JDBCUtil.initPreparedSql(params);
            return JDBCUtil.executeUpdate(null);
        } catch (Exception e) {
            throw new RuntimeException("添加护理级别失败", e);
        } finally {
            JDBCUtil.close();
        }
    }

    @Override
    public List<NurseContent> getAssignedProjectsByLevelId(Integer levelId) {
        List<NurseContent> list = new ArrayList<>();
        try {
            JDBCUtil.initConnection();
            String sql = "SELECT nc.* FROM nursecontent nc " +
                    "JOIN nurselevelitem nli ON nc.id = nli.item_id " +
                    "WHERE nli.level_id = ? AND nc.is_deleted = 0";
            JDBCUtil.initPreparedStatement(sql);
            List<Object> params = new ArrayList<>();
            params.add(levelId);
            JDBCUtil.initPreparedSql(params);
            JDBCUtil.executeQuery(null);
            ResultSet rs = JDBCUtil.getResultSet();

            while (rs.next()) {
                list.add(mapResultSetToContent(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("查询当前级别已配置的项目列表失败", e);
        } finally {
            JDBCUtil.close();
        }
        return list;
    }

    @Override
    public int removeProjectFromLevel(Integer levelId, Integer itemId) {
        try {
            JDBCUtil.initConnection();
            String sql = "DELETE FROM nurselevelitem WHERE level_id = ? AND item_id = ?";
            JDBCUtil.initPreparedStatement(sql);
            List<Object> params = new ArrayList<>();
            params.add(levelId);
            params.add(itemId);
            JDBCUtil.initPreparedSql(params);
            return JDBCUtil.executeUpdate(null);
        } catch (Exception e) {
            throw new RuntimeException("移除护理项目失败", e);
        } finally {
            JDBCUtil.close();
        }
    }

    @Override
    public List<NurseContent> getAllEnabledProjects() {
        List<NurseContent> list = new ArrayList<>();
        try {
            JDBCUtil.initConnection();
            //查询所有状态为 1启用 的项目
            String sql = "SELECT * FROM nursecontent WHERE status = 1 AND is_deleted = 0";
            JDBCUtil.initPreparedStatement(sql);
            JDBCUtil.executeQuery(null);
            ResultSet rs = JDBCUtil.getResultSet();

            while (rs.next()) {
                list.add(mapResultSetToContent(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("查询所有启用状态护理项目失败", e);
        } finally {
            JDBCUtil.close();
        }
        return list;
    }

    @Override
    public int addProjectToLevel(Integer levelId, Integer itemId) {
        try {
            JDBCUtil.initConnection();
            String sql = "INSERT INTO nurselevelitem (level_id, item_id) VALUES (?, ?)";
            JDBCUtil.initPreparedStatement(sql);
            List<Object> params = new ArrayList<>();
            params.add(levelId);
            params.add(itemId);
            JDBCUtil.initPreparedSql(params);
            return JDBCUtil.executeUpdate(null);
        } catch (Exception e) {
            throw new RuntimeException("添加护理项目到级别失败", e);
        } finally {
            JDBCUtil.close();
        }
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
