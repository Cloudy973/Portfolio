package com.neusoft.service;

import com.neusoft.entity.User;

import java.util.List;

public interface IUserService {

    User login(String username, String password); // 登录

    List<User> queryUsers(String nickname, Integer roleId); // 查用户

    List<User> getAllStewards(); // 查所有健康管家

    int addUser(User user); // 新增用户

    int updateUser(User user); // 改用户

    int deleteUser(Integer id); // 删用户

    int resetPassword(Integer id); // 重置密码
}
