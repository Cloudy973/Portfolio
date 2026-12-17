package com.neusoft.metricspro.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("report_item_tab")
public class ReportItem {

    @TableId
    private Integer id;

    private Integer reportId;

    private String itemName;

    private String itemCode;

    private String itemValue;

    private String unit;

    private String refRange;

    /** 高 / 中 / 低 */
    private String confidence;

    /** 偏高 / 正常 / 偏低 / 待校对 */
    private String status;

    private Integer sortNo;
}
