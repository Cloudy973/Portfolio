package com.neusoft.dao;

import com.neusoft.entity.Menu;

import java.util.List;

public interface IMenuDao {

    // 根据角色id查菜单
    List<Menu> getMenuTreeByRole(Integer roleId);

    // 查这个角色有哪些菜单
    List<Menu> getMenusByRole(Integer roleId);
}