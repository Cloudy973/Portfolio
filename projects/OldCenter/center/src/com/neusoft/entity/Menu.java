package com.neusoft.entity;

import java.util.ArrayList;
import java.util.List;

/**
 * 菜单实体，对应 menu 表。
 *
 * <p>支持父子结构：{@code parentId} 为 null 表示一级菜单，
 * 子菜单通过 {@link #children} 挂载，便于控制台按层级打印。</p>
 */
public class Menu {

    private Integer id;
    private String menusIndex;   // 一级菜单索引
    private String title;        // 菜单标题
    private String icon;         // 菜单图标
    private String path;         // 菜单路径
    private Integer parentId;    // 父级Id，null 表示一级菜单

    /** 扩展字段：子菜单列表 */
    private List<Menu> children = new ArrayList<>();

    public Menu() {
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getMenusIndex() {
        return menusIndex;
    }

    public void setMenusIndex(String menusIndex) {
        this.menusIndex = menusIndex;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getIcon() {
        return icon;
    }

    public void setIcon(String icon) {
        this.icon = icon;
    }

    public String getPath() {
        return path;
    }

    public void setPath(String path) {
        this.path = path;
    }

    public Integer getParentId() {
        return parentId;
    }

    public void setParentId(Integer parentId) {
        this.parentId = parentId;
    }

    public List<Menu> getChildren() {
        return children;
    }

    public void setChildren(List<Menu> children) {
        this.children = children;
    }

    public void addChild(Menu child) {
        this.children.add(child);
    }

    @Override
    public String toString() {
        return "Menu{id=" + id + ", title='" + title + '\'' + ", parentId=" + parentId + '}';
    }
}
