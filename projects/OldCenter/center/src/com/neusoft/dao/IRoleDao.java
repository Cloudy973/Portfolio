package com.neusoft.dao;

import com.neusoft.entity.Role;

import java.util.List;

public interface IRoleDao {

    // 查询全部未删除角色
    List<Role> getAllRoles();

    // 按ID查询角色
    Role getRoleById(Integer id);

}