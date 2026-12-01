package com.neusoft.test;

import com.neusoft.dao.INurseContentDao;
import com.neusoft.dao.impl.INurseContentDaoImpl;
import com.neusoft.entity.NurseContent;

import java.util.List;

public class NurseContentTest {
    public static void main(String[] args) {
        INurseContentDao dao = new INurseContentDaoImpl();

        try {
            // 1. 测试多条件组合查询：查询刚才插入的“特色中药泡脚”
            System.out.println("========== 1. 测试组合查询（搜索“中药泡脚”） ==========");
            List<NurseContent> searchList = dao.queryNurseContents(1, "中药泡脚");
            for (NurseContent c : searchList) {
                System.out.println("查询到项目 -> ID: " + c.getId() + " | 编号: " + c.getSerialNumber() + " | 名称: " + c.getNursingName() + " | 状态(1-启用): " + c.getStatus());
            }

            // 2. 测试修改项目状态为“停用(2)”：验证是否会自动触发从 nurselevelitem 中剔除关联记录
            System.out.println("\n========== 2. 测试将 ID=999 修改为停用状态 (触发联动剔除) ==========");
            NurseContent target = new NurseContent();
            target.setId(999);
            target.setSerialNumber("NC-999");
            target.setNursingName("特色中药泡脚(已停用)");
            target.setServicePrice("60.00");
            target.setMessage("活血化瘀，改善睡眠");
            target.setStatus(2); // 关键：修改为 2-停用
            target.setExecutionCycle("每天");
            target.setExecutionTimes("1次");

            int updateRows = dao.updateNurseContent(target);
            System.out.println("修改状态影响行数: " + updateRows);
            System.out.println(">>> 【验证点】请立刻去数据库刷新查看 `nurselevelitem` 表：原先关联 item_id=999 的记录应该已经被自动 DELETE 删除了！");

            // 3. 测试逻辑删除护理项目（如果想测试逻辑删除，可以取消下面代码的注释）
            /*
            System.out.println("\n========== 3. 测试逻辑删除护理项目 (ID=999) ==========");
            int deleteRows = dao.logicalDeleteNurseContent(999);
            System.out.println("逻辑删除影响行数: " + deleteRows);
            System.out.println(">>> 【验证点】请检查 nursecontent 表中 ID=999 的 is_deleted 是否变为 1");
            */

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}