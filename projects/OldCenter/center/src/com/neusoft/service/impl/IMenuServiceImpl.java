package com.neusoft.service.impl;

import com.neusoft.dao.IMenuDao;
import com.neusoft.dao.IRoleDao;
import com.neusoft.dao.impl.IMenuDaoImpl;
import com.neusoft.dao.impl.IRoleDaoImpl;
import com.neusoft.entity.Menu;
import com.neusoft.entity.Role;
import com.neusoft.service.IMenuService;

import java.util.List;

public class IMenuServiceImpl implements IMenuService {

    private final IMenuDao menuDao = new IMenuDaoImpl();
    private final IRoleDao roleDao = new IRoleDaoImpl();

    @Override
    public List<Role> getAllRoles() {
        return roleDao.getAllRoles();
    }

    @Override
    public List<Menu> getMenuTreeByRole(Integer roleId) {
        return menuDao.getMenuTreeByRole(roleId);
    }
}
