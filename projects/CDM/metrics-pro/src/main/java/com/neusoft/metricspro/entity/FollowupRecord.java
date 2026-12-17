package com.neusoft.metricspro.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

@Data
@TableName("followup_record_tab")
public class FollowupRecord {

    @TableId
    private Integer id;

    private Integer residentId;

    private Integer planId;

    private Integer seq;

    private String way;

    private Date followupTime;

    private String doctor;

    private String symptom;

    private String bp;

    private String bpAvg;

    private String medication;

    private String adverse;

    private String lifestyle;

    private String conclusion;

    private String action;

    /** 达标 / 未达标 */
    private String result;
}
