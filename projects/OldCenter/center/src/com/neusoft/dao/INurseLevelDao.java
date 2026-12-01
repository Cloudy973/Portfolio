package com.neusoft.dao;

import com.neusoft.entity.NurseContent;
import com.neusoft.entity.NurseLevel;

import java.util.List;

public interface INurseLevelDao {

    // 查询护理级别列表
    List<NurseLevel> getNurseLevelsByStatus(Integer levelStatus);

    // 修改护理级别状态
    int updateNurseLevelStatus(Integer id, Integer levelStatus);

    // 添加护理级别
    int addNurseLevel(String levelName, Integer levelStatus);

    // 查询当前级别已配置的护理项目列表
    List<NurseContent> getAssignedProjectsByLevelId(Integer levelId);

    // 移除当前级别下的某个护理项目
    int removeProjectFromLevel(Integer levelId, Integer itemId);

    // 查询所有启用状态下的护理项目
    List<NurseContent> getAllEnabledProjects();

    // 将护理项目添加到当前级别中
    int addProjectToLevel(Integer levelId, Integer itemId);

}