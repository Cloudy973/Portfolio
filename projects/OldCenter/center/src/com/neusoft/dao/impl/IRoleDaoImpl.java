package com.neusoft.dao.impl;

import com.neusoft.common.Common;
import com.neusoft.dao.IRoleDao;
import com.neusoft.entity.Role;
import com.neusoft.util.JDBCUtil;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class IRoleDaoImpl implements IRoleDao {

    @Override
    public List<Role> getAllRoles() {
        List<Role> list = new ArrayList<>();
        try {
            JDBCUtil.initConnection();
            String sql = "SELECT * FROM role WHERE is_deleted = ? ORDER BY id";
            JDBCUtil.initPreparedStatement(sql);
            List<Object> params = new ArrayList<>();
            params.add(Common.SHOWN);
            JDBCUtil.initPreparedSql(params);
            JDBCUtil.executeQuery(null);

            ResultSet rs = JDBCUtil.getResultSet();
            while (rs.next()) {
                list.add(getRole(rs));
            }
            return list;
        } catch (SQLException e) {
            throw new RuntimeException("查询角色列表失败", e);
        } finally {
            JDBCUtil.close();
        }
    }

    @Override
    public Role getRoleById(Integer id) {
        try {
            JDBCUtil.initConnection();
            String sql = "SELECT * FROM role WHERE id = ?";
            JDBCUtil.initPreparedStatement(sql);
            List<Object> params = new ArrayList<>();
            params.add(id);
            JDBCUtil.initPreparedSql(params);
            JDBCUtil.executeQuery(null);

            ResultSet rs = JDBCUtil.getResultSet();
            return rs.next() ? getRole(rs) : null;
        } catch (SQLException e) {
            throw new RuntimeException("按ID查询角色失败", e);
        } finally {
            JDBCUtil.close();
        }
    }

    private Role getRole(ResultSet rs) throws SQLException {
        Role role = new Role();
        role.setId(rs.getInt("id"));
        role.setCreateTime(rs.getTimestamp("create_time"));
        role.setUpdateTime(rs.getTimestamp("update_time"));
        role.setUpdateBy(rs.getString("update_by") == null ? null : Integer.parseInt(rs.getString("update_by")));
        role.setIsDeleted(rs.getInt("is_deleted"));
        role.setName(rs.getString("name"));
        return role;
    }
}
