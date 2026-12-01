package com.neusoft.dao.impl;

import com.neusoft.dao.IMenuDao;
import com.neusoft.entity.Menu;
import com.neusoft.util.JDBCUtil;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class IMenuDaoImpl implements IMenuDao {

    @Override
    public List<Menu> getMenusByRole(Integer roleId) {
        List<Menu> list = new ArrayList<>();
        try {
            JDBCUtil.initConnection();
            String sql = "SELECT m.* FROM menu m "
                    + "JOIN rolemenu rm ON m.id = rm.menu "
                    + "WHERE rm.role_id = ? "
                    + "ORDER BY (m.parent_id IS NULL) DESC, m.parent_id, m.id";
            JDBCUtil.initPreparedStatement(sql);
            List<Object> params = new ArrayList<>();
            params.add(roleId);
            JDBCUtil.initPreparedSql(params);
            JDBCUtil.executeQuery(null);

            ResultSet rs = JDBCUtil.getResultSet();
            while (rs.next()) {
                list.add(getMenu(rs));
            }
            return list;
        } catch (SQLException e) {
            throw new RuntimeException("按角色查询菜单失败", e);
        } finally {
            JDBCUtil.close();
        }
    }

    @Override
    public List<Menu> getMenuTreeByRole(Integer roleId) {
        List<Menu> flat = getMenusByRole(roleId);
        java.util.Map<Integer, Menu> byId = new java.util.LinkedHashMap<>();
        for (Menu m : flat) {
            byId.put(m.getId(), m);
        }

        List<Menu> roots = new ArrayList<>();
        for (Menu m : flat) {
            if (m.getParentId() == null) {
                roots.add(m);
            } else {
                Menu parent = byId.get(m.getParentId());
                if (parent != null) {
                    parent.addChild(m);
                }
            }
        }
        return roots;
    }

    private Menu getMenu(ResultSet rs) throws SQLException {
        Menu menu = new Menu();
        menu.setId(rs.getInt("id"));
        menu.setMenusIndex(rs.getString("menus_index"));
        menu.setTitle(rs.getString("title"));
        menu.setIcon(rs.getString("icon"));
        menu.setPath(rs.getString("path"));
        menu.setParentId(rs.getString("parent_id") == null ? null : Integer.parseInt(rs.getString("parent_id")));
        return menu;
    }
}
