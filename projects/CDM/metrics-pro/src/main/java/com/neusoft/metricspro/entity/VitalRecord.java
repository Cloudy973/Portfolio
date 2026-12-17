package com.neusoft.metricspro.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

@Data
@TableName("vital_record_tab")
public class VitalRecord {

    @TableId
    private Integer id;

    private Integer residentId;

    /** bp_sys / bp_dia / glucose / hba1c / ldl / weight */
    private String indicator;

    private Float value;

    private String unit;

    private Date measuredAt;

    private String source;
}
