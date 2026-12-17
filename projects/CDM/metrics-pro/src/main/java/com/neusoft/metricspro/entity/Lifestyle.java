package com.neusoft.metricspro.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

@Data
@TableName("lifestyle_tab")
public class Lifestyle {

    @TableId
    private Integer id;

    private Integer residentId;

    private String smoking;

    private String drinking;

    private String diet;

    private String exercise;

    private String sleep;

    private String mental;

    private Date assessedAt;
}
