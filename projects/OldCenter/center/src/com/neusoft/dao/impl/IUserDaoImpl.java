package com.neusoft.dao.impl;

import com.neusoft.common.Common;
import com.neusoft.dao.IUserDao;
import com.neusoft.entity.User;
import com.neusoft.util.JDBCUtil;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class IUserDaoImpl implements IUserDao {
    private static final String BASE_SELECT =
            "SELECT u.*, r.name AS role_name FROM user u "
                    + "LEFT JOIN role r ON u.role_id = r.id AND r.is_deleted = 0 ";

    @Override
    public User login(String username, String password) {
        if (username == null || password == null
                || username.trim().isEmpty() || password.isEmpty()) {
            return null;
        }
        try {
            JDBCUtil.initConnection();
            String sql = BASE_SELECT + "WHERE u.username = ? AND u.password = ? AND u.is_deleted = ?";
            JDBCUtil.initPreparedStatement(sql);
            List<Object> params = new ArrayList<>();
            params.add(username.trim());
            params.add(password);
            params.add(Common.SHOWN);
            JDBCUtil.initPreparedSql(params);
            JDBCUtil.executeQuery(null);

            ResultSet rs = JDBCUtil.getResultSet();
            if (rs.next()) {
                return getUser(rs);
            }
            return null;
        } catch (SQLException e) {
            throw new RuntimeException("登录查询失败", e);
        } finally {
            JDBCUtil.close();
        }
    }

    @Override
    public User getUserById(Integer id) {
        try {
            JDBCUtil.initConnection();
            String sql = BASE_SELECT + "WHERE u.id = ?";
            JDBCUtil.initPreparedStatement(sql);
            List<Object> params = new ArrayList<>();
            params.add(id);
            JDBCUtil.initPreparedSql(params);
            JDBCUtil.executeQuery(null);
            ResultSet rs = JDBCUtil.getResultSet();
            return rs.next() ? getUser(rs) : null;
        } catch (SQLException e) {
            throw new RuntimeException("按ID查询用户失败", e);
        } finally {
            JDBCUtil.close();
        }
    }

    @Override
    public User getUserByUsername(String username) {
        try {
            JDBCUtil.initConnection();
            String sql = BASE_SELECT + "WHERE u.username = ? AND u.is_deleted = ?";
            JDBCUtil.initPreparedStatement(sql);
            List<Object> params = new ArrayList<>();
            params.add(username);
            params.add(Common.SHOWN);
            JDBCUtil.initPreparedSql(params);
            JDBCUtil.executeQuery(null);
            ResultSet rs = JDBCUtil.getResultSet();
            return rs.next() ? getUser(rs) : null;
        } catch (SQLException e) {
            throw new RuntimeException("按账号查询用户失败", e);
        } finally {
            JDBCUtil.close();
        }
    }

    @Override
    public List<User> queryUsers(String nickname, Integer roleId) {
        List<User> list = new ArrayList<>();
        try {
            JDBCUtil.initConnection();

            String sql = BASE_SELECT + "WHERE u.is_deleted = ?";
            List<Object> params = new ArrayList<>();
            params.add(Common.SHOWN);

            if (nickname != null && !nickname.trim().isEmpty()) {
                sql = sql + " AND u.nickname LIKE ?";
                params.add("%" + nickname.trim() + "%");
            }
            if (roleId != null) {
                sql = sql + " AND u.role_id = ?";
                params.add(roleId);
            }
            sql = sql + " ORDER BY u.role_id, u.id";

            JDBCUtil.initPreparedStatement(sql);
            JDBCUtil.initPreparedSql(params);
            JDBCUtil.executeQuery(null);

            ResultSet rs = JDBCUtil.getResultSet();
            while (rs.next()) {
                list.add(getUser(rs));
            }
            return list;
        } catch (SQLException e) {
            throw new RuntimeException("查询用户列表失败", e);
        } finally {
            JDBCUtil.close();
        }
    }

    @Override
    public List<User> getAllStewards() {
        return queryUsers(null, Common.ROLE_STEWARD);
    }

    @Override
    public int addUser(User user) {
        try {
            JDBCUtil.initConnection();

            // 需求附录：录入员工信息时密码默认设置为手机号码后 6 位
            String password = user.getPassword();
            if (password == null || password.trim().isEmpty()) {
                password = tail6(user.getPhoneNumber());
                user.setPassword(password);
            }

            String sql = "INSERT INTO user "
                    + "(create_time, create_by, is_deleted, nickname, username, password, sex, email, phone_number, role_id) "
                    + "VALUES (NOW(6), ?, ?, ?, ?, ?, ?, ?, ?, ?)";
            JDBCUtil.initPreparedStatement(sql);

            List<Object> params = new ArrayList<>();
            params.add(user.getCreateBy());
            params.add(Common.SHOWN);
            params.add(user.getNickname());
            params.add(user.getUsername());
            params.add(password);
            params.add(user.getSex());
            params.add(user.getEmail());
            params.add(user.getPhoneNumber());
            params.add(user.getRoleId());
            JDBCUtil.initPreparedSql(params);

            int rows = JDBCUtil.executeUpdate(null);
            return rows > 0 ? JDBCUtil.getLastInsertId() : -1;
        } catch (Exception e) {
            throw new RuntimeException("新增用户失败：" + e.getMessage(), e);
        } finally {
            JDBCUtil.close();
        }
    }

    @Override
    public int updateUser(User user) {
        try {
            JDBCUtil.initConnection();

            boolean changePassword = user.getPassword() != null && !user.getPassword().trim().isEmpty();

            String sql = "UPDATE user SET nickname = ?, sex = ?, email = ?, "
                    + "phone_number = ?, role_id = ?, update_time = NOW() "
                    + (changePassword ? ", password = ? " : "")
                    + "WHERE id = ?";
            JDBCUtil.initPreparedStatement(sql);

            List<Object> params = new ArrayList<>();
            params.add(user.getNickname());
            params.add(user.getSex());
            params.add(user.getEmail());
            params.add(user.getPhoneNumber());
            params.add(user.getRoleId());
            if (changePassword) {
                params.add(user.getPassword());
            }
            params.add(user.getId());
            JDBCUtil.initPreparedSql(params);

            return JDBCUtil.executeUpdate(null);
        } catch (Exception e) {
            throw new RuntimeException("修改用户失败：" + e.getMessage(), e);
        } finally {
            JDBCUtil.close();
        }
    }

    @Override
    public int logicalDeleteUser(Integer id) {
        try {
            JDBCUtil.initConnection();
            String sql = "UPDATE user SET is_deleted = ?, update_time = NOW() WHERE id = ?";
            JDBCUtil.initPreparedStatement(sql);
            List<Object> params = new ArrayList<>();
            params.add(Common.HIDDEN);
            params.add(id);
            JDBCUtil.initPreparedSql(params);
            return JDBCUtil.executeUpdate(null);
        } catch (Exception e) {
            throw new RuntimeException("删除用户失败", e);
        } finally {
            JDBCUtil.close();
        }
    }

    @Override
    public int resetPasswordToPhoneTail(Integer id) {
        try {
            User user = getUserById(id);
            if (user == null) {
                return -1;
            }
            JDBCUtil.initConnection();
            String sql = "UPDATE user SET password = ?, update_time = NOW() WHERE id = ?";
            JDBCUtil.initPreparedStatement(sql);
            List<Object> params = new ArrayList<>();
            params.add(tail6(user.getPhoneNumber()));
            params.add(id);
            JDBCUtil.initPreparedSql(params);
            return JDBCUtil.executeUpdate(null);
        } catch (Exception e) {
            throw new RuntimeException("重置密码失败", e);
        } finally {
            JDBCUtil.close();
        }
    }
    //取手机号后 6 位作为默认密码
    private String tail6(String phone) {
        if (phone == null) {
            return "";
        }
        String p = phone.trim();
        return p.length() <= 6 ? p : p.substring(p.length() - 6);
    }

    private User getUser(ResultSet rs) throws SQLException {
        User user = new User();
        user.setId(rs.getInt("id"));
        user.setCreateTime(rs.getTimestamp("create_time"));
        user.setCreateBy(rs.getString("create_by") == null ? null : Integer.parseInt(rs.getString("create_by")));
        user.setUpdateTime(rs.getTimestamp("update_time"));
        user.setUpdateBy(rs.getString("update_by") == null ? null : Integer.parseInt(rs.getString("update_by")));
        user.setIsDeleted(rs.getInt("is_deleted"));
        user.setNickname(rs.getString("nickname"));
        user.setUsername(rs.getString("username"));
        user.setPassword(rs.getString("password"));
        user.setSex(rs.getString("sex") == null ? null : Integer.parseInt(rs.getString("sex")));
        user.setEmail(rs.getString("email"));
        user.setPhoneNumber(rs.getString("phone_number"));
        user.setRoleId(rs.getString("role_id") == null ? null : Integer.parseInt(rs.getString("role_id")));
        user.setRoleName(rs.getString("role_name"));
        return user;
    }
}
