package com.neusoft.metricspro.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.neusoft.metricspro.dao.IHealthReportMapper;
import com.neusoft.metricspro.dao.IReportItemMapper;
import com.neusoft.metricspro.dao.IResidentMapper;
import com.neusoft.metricspro.entity.HealthReport;
import com.neusoft.metricspro.entity.ReportItem;
import com.neusoft.metricspro.entity.Resident;
import com.neusoft.metricspro.service.IReportService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@Slf4j
public class ReportServiceImpl implements IReportService {

    @Autowired
    private IHealthReportMapper reportMapper;

    @Autowired
    private IReportItemMapper itemMapper;

    @Autowired
    private IResidentMapper residentMapper;

    @Override
    public List getPending() {
        QueryWrapper queryWrapper = new QueryWrapper();
        queryWrapper.eq("status", "待校对");
        queryWrapper.orderByDesc("report_date");
        List<HealthReport> reports = reportMapper.selectList(queryWrapper);

        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
        List result = new ArrayList();
        for (int i = 0; i < reports.size(); i++) {
            HealthReport report = reports.get(i);
            Resident resident = residentMapper.selectById(report.getResidentId());
            Map row = new HashMap();
            row.put("id", report.getId());
            row.put("residentId", report.getResidentId());
            row.put("residentName", resident == null ? "" : resident.getName());
            row.put("reportType", report.getReportType());
            row.put("org", report.getOrg());
            row.put("reportDate", report.getReportDate() == null ? "" : dateFormat.format(report.getReportDate()));
            row.put("pageCount", report.getPageCount());
            row.put("status", report.getStatus());
            row.put("avgConfidence", report.getAvgConfidence());
            row.put("originalText", report.getOriginalText());
            result.add(row);
        }
        return result;
    }

    @Override
    public List getItems(Integer reportId) {
        QueryWrapper queryWrapper = new QueryWrapper();
        queryWrapper.eq("report_id", reportId);
        queryWrapper.orderByAsc("sort_no");
        List<ReportItem> items = itemMapper.selectList(queryWrapper);

        List result = new ArrayList();
        for (int i = 0; i < items.size(); i++) {
            ReportItem item = items.get(i);
            Map row = new HashMap();
            row.put("id", item.getId());
            row.put("id", item.getId());
            row.put("itemName", item.getItemName());
            row.put("itemCode", item.getItemCode());
            row.put("itemValue", item.getItemValue());
            row.put("unit", item.getUnit());
            row.put("refRange", item.getRefRange());
            row.put("confidence", item.getConfidence());
            row.put("status", item.getStatus());
            result.add(row);
        }
        return result;
    }

    @Override
    public Map archiveReport(Integer reportId, Map body) {
        HealthReport report = reportMapper.selectById(reportId);
        if (report == null) {
            return null;
        }
        report.setStatus(String.valueOf(body.get("status")));
        reportMapper.updateById(report);

        Map map = new HashMap();
        map.put("id", report.getId());
        map.put("status", report.getStatus());
        return map;
    }

    @Override
    public List updateItems(Integer reportId, Map body) {
        List items = (List) body.get("items");
        if (items != null) {
            for (int i = 0; i < items.size(); i++) {
                Map row = (Map) items.get(i);
                if (row.get("id") == null) {
                    continue;
                }
                Integer id = Integer.valueOf(String.valueOf(row.get("id")));
                ReportItem item = itemMapper.selectById(id);
                if (item == null || !Integer.valueOf(reportId).equals(item.getReportId())) {
                    continue;
                }
                if (row.get("value") != null) {
                    item.setItemValue(String.valueOf(row.get("value")));
                }
                if (row.get("status") != null) {
                    item.setStatus(String.valueOf(row.get("status")));
                }
                itemMapper.updateById(item);
            }
        }
        return getItems(reportId);
    }
}
