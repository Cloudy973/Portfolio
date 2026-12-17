package com.neusoft.metricspro.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

@Data
@TableName("body_metrics_tab")
public class BodyMetrics {

    @TableId
    private Integer id;

    @TableField("user_id")
    private String uId;

    private Integer hypertensionHigh;

    private Integer hypotensionLow;

    private Float bloodSugar;

    private Date measurementDate;

}