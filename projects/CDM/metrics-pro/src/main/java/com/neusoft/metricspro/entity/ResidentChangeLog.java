package com.neusoft.metricspro.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

@Data
@TableName("resident_change_log")
public class ResidentChangeLog {

    @TableId
    private Integer id;

    private Integer residentId;

    private String fieldName;

    private String fieldLabel;

    private String oldValue;

    private String newValue;

    private String operator;

    private String changeReason;

    private Date changedAt;
}
