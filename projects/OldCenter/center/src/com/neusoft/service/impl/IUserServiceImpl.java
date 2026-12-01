package com.neusoft.service.impl;

import com.neusoft.dao.IUserDao;
import com.neusoft.dao.impl.IUserDaoImpl;
import com.neusoft.entity.User;
import com.neusoft.service.IUserService;

import java.util.List;

public class IUserServiceImpl implements IUserService {

    private final IUserDao userDao = new IUserDaoImpl();

    @Override
    public User login(String username, String password) {
        return userDao.login(username, password);
    }

    @Override
    public List<User> queryUsers(String nickname, Integer roleId) {
        return userDao.queryUsers(nickname, roleId);
    }

    @Override
    public List<User> getAllStewards() {
        return userDao.getAllStewards();
    }

    @Override
    public int addUser(User user) {
        if (userDao.getUserByUsername(user.getUsername()) != null) {
            throw new RuntimeException("账号「" + user.getUsername() + "」已存在，请更换");
        }
        return userDao.addUser(user);
    }

    @Override
    public int updateUser(User user) {
        return userDao.updateUser(user);
    }

    @Override
    public int deleteUser(Integer id) {
        return userDao.logicalDeleteUser(id);
    }

    @Override
    public int resetPassword(Integer id) {
        return userDao.resetPasswordToPhoneTail(id);
    }
}
