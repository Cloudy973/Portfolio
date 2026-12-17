package com.neusoft.metricspro.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

@Data
@TableName("alert_tab")
public class Alert {

    @TableId
    private Integer id;

    private Integer residentId;

    /** 一级 / 二级 / 三级 */
    private String level;

    private String title;

    private String detail;

    /** 待处置 / 已处置 */
    private String status;

    private Date createdAt;

    private Date handledAt;

    private String handleAction;

    private String handleRemark;

    private String handler;
}
