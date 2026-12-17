package com.neusoft.metricspro.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

@Data
@TableName("consultation_tab")
public class Consultation {

    @TableId
    private Integer id;

    private String consultNo;

    private Integer residentId;

    private String question;

    private String applyDoctor;

    private Date applyTime;

    private String specialist;

    private String specialistDept;

    private Date deadlineTime;

    /** 待回复 / 已回复 / 已归档 */
    private String status;

    private String opinion;

    private Date repliedTime;

    private Date createdAt;
}
