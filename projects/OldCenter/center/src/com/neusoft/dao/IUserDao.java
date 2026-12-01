package com.neusoft.dao;

import com.neusoft.entity.User;

import java.util.List;

public interface IUserDao {

    // 根据账号和密码登录
    User login(String username, String password);

    // 按id查用户
    User getUserById(Integer id);

    // 按账号查用户
    User getUserByUsername(String username);

    // 查用户列表
    List<User> queryUsers(String nickname, Integer roleId);

    // 查所有的健康管家
    List<User> getAllStewards();

    // 新增用户
    int addUser(User user);

    // 改用户信息
    int updateUser(User user);

    // 逻辑删除用户
    int logicalDeleteUser(Integer id);

    // 重置密码为默认手机号后六位
    int resetPasswordToPhoneTail(Integer id);

}