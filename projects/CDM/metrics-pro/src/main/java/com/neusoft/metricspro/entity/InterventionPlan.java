package com.neusoft.metricspro.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

@Data
@TableName("intervention_plan_tab")
public class InterventionPlan {

    @TableId
    private Integer id;

    private Integer residentId;

    private String templateName;

    private String version;

    private Date effectiveDate;

    private String doctor;

    private String status;

    private Date createdAt;
}
