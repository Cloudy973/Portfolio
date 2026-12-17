package com.neusoft.metricspro.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

@Data
@TableName("followup_task_tab")
public class FollowupTask {

    @TableId
    private Integer id;

    private Integer residentId;

    private Date taskTime;

    private String taskType;

    private String content;

    /** 待办 / 紧急 / 已完成 */
    private String status;
}
