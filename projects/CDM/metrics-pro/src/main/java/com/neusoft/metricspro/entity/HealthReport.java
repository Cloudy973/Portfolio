package com.neusoft.metricspro.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

@Data
@TableName("health_report_tab")
public class HealthReport {

    @TableId
    private Integer id;

    private Integer residentId;

    private String reportType;

    private String org;

    private Date reportDate;

    private Integer pageCount;

    private String fileUrl;

    private String status;

    private Float avgConfidence;

    private String originalText;

    private Date createdAt;
}
