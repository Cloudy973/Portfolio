package com.neusoft.metricspro.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("plan_section_tab")
public class PlanSection {

    @TableId
    private Integer id;

    private Integer planId;

    /** 指标目标 / 监测计划 / 用药计划 / 饮食处方 / 运动处方 / 随访安排 */
    private String section;

    private Integer sortNo;

    private String content;
}
