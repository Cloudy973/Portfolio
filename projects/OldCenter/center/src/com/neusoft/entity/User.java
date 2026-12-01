package com.neusoft.entity;

import java.util.Date;

/**
 * 用户实体，对应 user 表（含 role 联表得到的角色名）。
 */
public class User {

    private Integer id;
    private Date createTime;      // 创建时间
    private Integer createBy;     // 创建者
    private Date updateTime;      // 更新时间
    private Integer updateBy;     // 更新者
    private Integer isDeleted;    // 逻辑删除标记（0：显示；1：隐藏）
    private String nickname;      // 真实姓名
    private String username;      // 系统账号
    private String password;      // 密码
    private Integer sex;          // 性别（0：女 1：男）
    private String email;         // 邮箱
    private String phoneNumber;   // 电话号码
    private Integer roleId;       // 系统角色编号（1-管理员 2-健康管家）

    /** 扩展字段：角色名，来自 role 表联查，非 user 表字段 */
    private String roleName;

    public User() {
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }

    public Integer getCreateBy() {
        return createBy;
    }

    public void setCreateBy(Integer createBy) {
        this.createBy = createBy;
    }

    public Date getUpdateTime() {
        return updateTime;
    }

    public void setUpdateTime(Date updateTime) {
        this.updateTime = updateTime;
    }

    public Integer getUpdateBy() {
        return updateBy;
    }

    public void setUpdateBy(Integer updateBy) {
        this.updateBy = updateBy;
    }

    public Integer getIsDeleted() {
        return isDeleted;
    }

    public void setIsDeleted(Integer isDeleted) {
        this.isDeleted = isDeleted;
    }

    public String getNickname() {
        return nickname;
    }

    public void setNickname(String nickname) {
        this.nickname = nickname;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public Integer getSex() {
        return sex;
    }

    public void setSex(Integer sex) {
        this.sex = sex;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public Integer getRoleId() {
        return roleId;
    }

    public void setRoleId(Integer roleId) {
        this.roleId = roleId;
    }

    public String getRoleName() {
        return roleName;
    }

    public void setRoleName(String roleName) {
        this.roleName = roleName;
    }

    /** 是否为系统管理员 */
    public boolean isAdmin() {
        return roleId != null && roleId == 1;
    }

    /** 是否为健康管家 */
    public boolean isSteward() {
        return roleId != null && roleId == 2;
    }

    @Override
    public String toString() {
        return "User{" + "id=" + id
                + ", nickname='" + nickname + '\''
                + ", username='" + username + '\''
                + ", sex=" + sex
                + ", phoneNumber='" + phoneNumber + '\''
                + ", roleId=" + roleId
                + ", roleName='" + roleName + '\''
                + ", isDeleted=" + isDeleted
                + '}';
    }
}
