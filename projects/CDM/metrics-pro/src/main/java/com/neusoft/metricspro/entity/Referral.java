package com.neusoft.metricspro.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

@Data
@TableName("referral_tab")
public class Referral {

    @TableId
    private Integer id;

    private String referralNo;

    private Integer residentId;

    private String reason;

    /** 紧急程度：普通 / 紧急 */
    private String urgency;

    private String targetOrg;

    private String targetDept;

    private String measures;

    /** 待接收 / 已接收 / 已回写 / 已回归 */
    private String status;

    private String applyDoctor;

    private Date applyTime;

    private String receiveDoctor;

    private Date receiveTime;

    private String replyConclusion;

    private String replyExam;

    private String replyAdvice;

    private Date replyTime;

    private Date returnTime;

    private Date createdAt;
}
