package com.neusoft.service;

import com.neusoft.entity.Menu;
import com.neusoft.entity.Role;

import java.util.List;

public interface IMenuService {

    List<Role> getAllRoles(); // 查所有角色

    List<Menu> getMenuTreeByRole(Integer roleId); // 按角色查菜单树
}
