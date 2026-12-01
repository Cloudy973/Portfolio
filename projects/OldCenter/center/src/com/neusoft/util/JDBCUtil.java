package com.neusoft.util;

import com.neusoft.common.Common;

import java.sql.*;
import java.util.List;

public class JDBCUtil {

    private static Connection connection;
    private static Statement statement;
    private static PreparedStatement preparedStatement;
    private static ResultSet resultSet;

    public static void initConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                return;
            }
            connection = DriverManager.getConnection(
                    Common.DB_URL,
                    Common.DB_USER,
                    Common.DB_PASSWORD
            );
        } catch (SQLException e) {
            throw new RuntimeException("无法连接数据库：" + e.getMessage(), e);
        }
    }

    public static Connection getConnection() {
        initConnection();
        return connection;
    }

    public static void initPreparedStatement(String sql) {
        if (sql == null || "".equals(sql)) {
            return;
        }
        try {
            preparedStatement = connection.prepareStatement(sql);
        } catch (SQLException e) {
            throw new RuntimeException("预编译 SQL 失败：" + e.getMessage(), e);
        }
    }
    public static int executeUpdate(String sql) {
        try {
            if (preparedStatement != null) {
                return preparedStatement.executeUpdate();
            }
            if (statement != null && sql != null) {
                return statement.executeUpdate(sql);
            }
        } catch (SQLException e) {
            throw new RuntimeException("执行更新失败：" + e.getMessage(), e);
        }
        return -1;
    }

    public static int getLastInsertId() {
        Statement keyStatement = null;
        ResultSet keys = null;
        try {
            keyStatement = connection.createStatement();
            keys = keyStatement.executeQuery("SELECT LAST_INSERT_ID()");
            if (keys.next()) {
                return keys.getInt(1);
            }
            return -1;
        } catch (SQLException e) {
            throw new RuntimeException("读取新记录编号失败：" + e.getMessage(), e);
        } finally {
            try {
                if (keys != null) {
                    keys.close();
                }
            } catch (SQLException ignored) {
            }
            try {
                if (keyStatement != null) {
                    keyStatement.close();
                }
            } catch (SQLException ignored) {
            }
        }
    }

    public static void executeQuery(String sql) {
        try {
            if (preparedStatement != null) {
                resultSet = preparedStatement.executeQuery();
            } else if (statement != null && sql != null) {
                resultSet = statement.executeQuery(sql);
            } else {
                throw new RuntimeException("没有可用的查询对象");
            }
        } catch (SQLException e) {
            throw new RuntimeException("执行查询失败：" + e.getMessage(), e);
        }
    }

    public static ResultSet getResultSet() {
        return resultSet;
    }
    /**
     * 依次为占位符赋值（下标从 1 开始）。
     */
    public static void initPreparedSql(List<Object> list) {
        if (list == null) {
            return;
        }
        for (int i = 0; i < list.size(); i++) {
            try {
                preparedStatement.setObject(i + 1, list.get(i));
            } catch (SQLException e) {
                throw new RuntimeException("SQL 参数绑定失败（第 " + (i + 1) + " 个）：" + e.getMessage(), e);
            }
        }
    }
    public static void close() {
        try {
            if (resultSet != null) {
                resultSet.close();
                resultSet = null;
            }
        } catch (SQLException ignored) {
        }
        try {
            if (preparedStatement != null) {
                preparedStatement.close();
                preparedStatement = null;
            }
        } catch (SQLException ignored) {
        }
        try {
            if (statement != null) {
                statement.close();
                statement = null;
            }
        } catch (SQLException ignored) {
        }
        try {
            if (connection != null && !connection.isClosed()) {
                try {
                    connection.setAutoCommit(true);
                } catch (SQLException ignored) {
                }
                connection.close();
            }
        } catch (SQLException ignored) {
        } finally {
            connection = null;
        }
    }

}
