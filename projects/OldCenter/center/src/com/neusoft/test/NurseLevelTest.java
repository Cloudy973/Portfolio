package com.neusoft.test;

import com.neusoft.dao.INurseLevelDao;
import com.neusoft.dao.impl.INurseLevelDaoImpl;
import com.neusoft.entity.NurseContent;
import com.neusoft.entity.NurseLevel;

import java.util.List;

public class NurseLevelTest {
    public static void main(String[] args) {
        INurseLevelDao dao = new INurseLevelDaoImpl();

        try {
            // 测试添加护理级别
            System.out.println("========== 1. 测试添加护理级别 ==========");
            int addRows = dao.addNurseLevel("高级护理", 1);
            System.out.println("添加成功行数: " + addRows);

            // 测试查询护理级别列表
            System.out.println("\n========== 2. 测试查询启用状态的护理级别列表 ==========");
            List<NurseLevel> enabledLevels = dao.getNurseLevelsByStatus(1);
            for (NurseLevel l : enabledLevels) {
                System.out.println("级别ID: " + l.getId() + ", 名称: " + l.getLevelName() + ", 状态(1-启用): " + l.getLevelStatus());
            }

            // 测试修改护理级别状态
            System.out.println("\n========== 3. 测试修改护理级别状态 (ID=2 改为启用) ==========");
            int updateRows = dao.updateNurseLevelStatus(2, 1);
            System.out.println("修改状态影响行数: " + updateRows);

            // 测试项目配置：查询当前级别 (ID=1) 已配置的项目
            System.out.println("\n========== 4.1 查询护理级别 (ID=1) 已配置的项目 ==========");
            List<NurseContent> assignedList = dao.getAssignedProjectsByLevelId(1);
            for (NurseContent c : assignedList) {
                System.out.println("已配置项目ID: " + c.getId() + ", 项目名称: " + c.getNursingName());
            }

            // 5. 测试项目配置：查询所有启用状态的护理项目（用于添加选择）
            System.out.println("\n========== 4.2 查询所有启用状态的护理项目 ==========");
            List<NurseContent> allEnabled = dao.getAllEnabledProjects();
            for (NurseContent c : allEnabled) {
                System.out.println("可选项目ID: " + c.getId() + ", 名称: " + c.getNursingName());
            }

            // 6. 测试项目配置：将项目 (ID=102, 协助喂饭) 添加到护理级别 (ID=1) 中
            System.out.println("\n========== 4.3 将项目 (ID=102) 添加到级别 (ID=1) ==========");
            int linkRows = dao.addProjectToLevel(1, 102);
            System.out.println("添加关联影响行数: " + linkRows);

            // 7. 测试项目配置：从护理级别 (ID=1) 中移除项目 (ID=101)
            System.out.println("\n========== 4.4 从级别 (ID=1) 中移除项目 (ID=101) ==========");
            int removeRows = dao.removeProjectFromLevel(1, 101);
            System.out.println("移除关联影响行数: " + removeRows);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}