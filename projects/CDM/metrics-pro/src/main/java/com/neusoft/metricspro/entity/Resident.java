package com.neusoft.metricspro.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

@Data
@TableName("resident_tab")
public class Resident {

    @TableId
    private Integer id;

    private String residentNo;

    private String name;

    private String gender;

    private Date birthDate;

    private String idCard;

    private String phone;

    private String nation;

    private String address;

    private String occupation;

    private String education;

    private String maritalStatus;

    private String insuranceType;

    /** 风险分层：红 / 黄 / 绿 */
    private String riskLevel;

    private String diseaseSummary;

    private Integer signed;

    private String status;

    private String lastBp;

    private Date lastFollowupDate;

    private Date updatedAt;
}
