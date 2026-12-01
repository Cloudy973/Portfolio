package com.neusoft.dao;

import com.neusoft.entity.NurseContent;
import java.util.List;

public interface INurseContentDao {
    //多条件组合查询护理项目信息列表
    List<NurseContent> queryNurseContents(Integer status, String nursingName);

    //添加护理项目：添加信息包括编号、名称、价格、状态、执行周期、执行次数、描述
    int addNurseContent(NurseContent content);

    //修改护理项目：对护理项目信息进行修改
    int updateNurseContent(NurseContent content);

    //护理项目逻辑删除(隐藏)：查询当前护理项目是否在护理级别项目列表中,如果在就需要进行剔除
    int logicalDeleteNurseContent(Integer id);

    //按ID查询护理项目
    NurseContent getContentById(Integer id);

    //查询全部启用状态的护理项目
    List<NurseContent> getAllEnabledContents();
}