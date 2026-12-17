package com.neusoft.metricspro.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.neusoft.metricspro.dao.IBodyMetricsMapper;
import com.neusoft.metricspro.dao.IVitalRecordMapper;
import com.neusoft.metricspro.entity.BodyMetrics;
import com.neusoft.metricspro.entity.VitalRecord;
import com.neusoft.metricspro.service.IBodyMetricsService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.*;

@Service
@Slf4j
public class IBodyMetricsServiceImpl implements IBodyMetricsService {

    @Autowired
    private IBodyMetricsMapper mapper;

    @Autowired
    private IVitalRecordMapper vitalMapper;

    @Override
    public Map getBodyMetrics(String userID, Integer days) {

        log.debug("====>getBodyMetrics(),参数userId:{},days:{}", userID, days);

        Map map = getByResident(userID, days);
        List dateList = (List) map.get("date");
        if (!dateList.isEmpty()) {
            log.debug("<========getBodyMetrics(),来源:vital_record_tab,size:{}", dateList.size());
            return map;
        }

        log.debug("====>getBodyMetrics(),vital_record_tab 无数据，回落到 body_metrics_tab");
        return getLegacyMetrics(userID, days);
    }


    @Override
    public Map getByResident(String residentId, Integer days) {

        QueryWrapper sysWrapper = new QueryWrapper();
        sysWrapper.eq("resident_id", residentId);
        sysWrapper.eq("indicator", "bp_sys");
        sysWrapper.orderByAsc("measured_at");
        Page sysPage = new Page(1, days);
        sysPage = vitalMapper.selectPage(sysPage, sysWrapper);

        QueryWrapper diaWrapper = new QueryWrapper();
        diaWrapper.eq("resident_id", residentId);
        diaWrapper.eq("indicator", "bp_dia");
        diaWrapper.orderByAsc("measured_at");
        Page diaPage = new Page(1, days);
        diaPage = vitalMapper.selectPage(diaPage, diaWrapper);

        List<VitalRecord> sysList = sysPage.getRecords();
        List<VitalRecord> diaList = diaPage.getRecords();

        DateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
        List highList = new ArrayList();
        List lowList = new ArrayList();
        List dateList = new ArrayList();

        for (int i = 0; i < sysList.size(); i++) {
            VitalRecord sys = sysList.get(i);
            dateList.add(dateFormat.format(sys.getMeasuredAt()));
            highList.add(sys.getValue().intValue());
            if (i < diaList.size()) {
                lowList.add(diaList.get(i).getValue().intValue());
            } else {
                lowList.add(0);
            }
        }

        Map map = new HashMap();
        map.put("date", dateList);
        map.put("high", highList);
        map.put("low", lowList);
        return map;
    }

    @Override
    public Map getBpAssessment(String residentId, Date asOf) {
        Map result = new HashMap();
        if (asOf == null) {
            asOf = getLatestVitalDate();
        }
        if (asOf == null) {
            result.put("status", "数据不足");
            result.put("reason", "暂无血压记录");
            return result;
        }

        QueryWrapper lastWrapper = new QueryWrapper();
        lastWrapper.eq("resident_id", residentId);
        lastWrapper.eq("indicator", "bp_sys");
        lastWrapper.le("measured_at", asOf);
        lastWrapper.orderByDesc("measured_at");
        Page lastPage = new Page(1, 1);
        lastPage = vitalMapper.selectPage(lastPage, lastWrapper);
        List<VitalRecord> lastList = lastPage.getRecords();
        if (lastList.isEmpty()) {
            result.put("status", "数据不足");
            result.put("reason", "暂无血压记录");
            return result;
        }

        Date lastDate = lastList.get(0).getMeasuredAt();
        long dayMillis = 24L * 60 * 60 * 1000;
        if (asOf.getTime() - lastDate.getTime() > 14 * dayMillis) {
            result.put("status", "数据不足");
            result.put("reason", "超过 14 日无有效血压测量");
            return result;
        }

        Date start = new Date(asOf.getTime() - 28 * dayMillis);

        QueryWrapper sysWrapper = new QueryWrapper();
        sysWrapper.eq("resident_id", residentId);
        sysWrapper.eq("indicator", "bp_sys");
        sysWrapper.ne("source", "report");
        sysWrapper.ge("measured_at", start);
        sysWrapper.le("measured_at", asOf);
        sysWrapper.orderByAsc("measured_at");
        Page sysPage = new Page(1, 100);
        sysPage = vitalMapper.selectPage(sysPage, sysWrapper);

        QueryWrapper diaWrapper = new QueryWrapper();
        diaWrapper.eq("resident_id", residentId);
        diaWrapper.eq("indicator", "bp_dia");
        diaWrapper.ne("source", "report");
        diaWrapper.ge("measured_at", start);
        diaWrapper.le("measured_at", asOf);
        diaWrapper.orderByAsc("measured_at");
        Page diaPage = new Page(1, 100);
        diaPage = vitalMapper.selectPage(diaPage, diaWrapper);

        List<VitalRecord> sysList = sysPage.getRecords();
        List<VitalRecord> diaList = diaPage.getRecords();
        int count = Math.min(sysList.size(), diaList.size());

        double sumSys = 0;
        double sumDia = 0;
        int pass = 0;
        for (int i = 0; i < count; i++) {
            double sys = sysList.get(i).getValue();
            double dia = diaList.get(i).getValue();
            sumSys += sys;
            sumDia += dia;
            if (sys < 140 && dia < 90) {
                pass++;
            }
        }

        DateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
        result.put("windowStart", dateFormat.format(start));
        result.put("windowEnd", dateFormat.format(asOf));
        result.put("count", count);
        if (count == 0) {
            result.put("status", "数据不足");
            result.put("reason", "近 4 周无有效血压测量");
            return result;
        }

        double meanSys = Math.round(sumSys / count * 10) / 10.0;
        double meanDia = Math.round(sumDia / count * 10) / 10.0;
        double passRatio = Math.round(pass * 100.0 / count * 10) / 10.0;
        boolean achieved = meanSys < 140 && meanDia < 90 && pass * 1.0 / count >= 0.7;

        result.put("meanSys", meanSys);
        result.put("meanDia", meanDia);
        result.put("passCount", pass);
        result.put("passRatio", passRatio);
        result.put("status", achieved ? "达标" : "未达标");
        return result;
    }

    private Date getLatestVitalDate() {
        QueryWrapper queryWrapper = new QueryWrapper();
        queryWrapper.orderByDesc("measured_at");
        Page page = new Page(1, 1);
        page = vitalMapper.selectPage(page, queryWrapper);
        List<VitalRecord> list = page.getRecords();
        if (list.isEmpty()) {
            return null;
        }
        return list.get(0).getMeasuredAt();
    }

    @Override
    public Map getTrend(String residentId, String indicator) {

        log.debug("====>getTrend(),residentId:{},indicator:{}", residentId, indicator);

        QueryWrapper queryWrapper = new QueryWrapper();
        queryWrapper.eq("resident_id", residentId);
        queryWrapper.eq("indicator", indicator);
        queryWrapper.orderByAsc("measured_at");

        Page page = new Page(1, 100);
        page = vitalMapper.selectPage(page, queryWrapper);

        List<VitalRecord> list = page.getRecords();
        DateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
        List dateList = new ArrayList();
        List valueList = new ArrayList();
        String unit = "";

        for (int i = 0; i < list.size(); i++) {
            VitalRecord record = list.get(i);
            dateList.add(dateFormat.format(record.getMeasuredAt()));
            valueList.add(record.getValue());
            unit = record.getUnit();
        }

        Map map = new HashMap();
        map.put("date", dateList);
        map.put("values", valueList);
        map.put("unit", unit);
        log.debug("<========getTrend(),size:{}", dateList.size());
        return map;
    }


    private Map getLegacyMetrics(String userID, Integer days) {

        QueryWrapper queryWrapper = new QueryWrapper();
        queryWrapper.eq("user_id", userID);
        queryWrapper.orderByDesc("Measurement_Date");

        Page page = new Page(1, days);
        page = mapper.selectPage(page, queryWrapper);

        List<BodyMetrics> list = page.getRecords();
        log.info("查询出近14天得记录是:{}", list);

        List highList = new ArrayList();
        List lowList = new ArrayList();
        List dateList = new ArrayList();

        for (int i = list.size() - 1; i >= 0; i--) {
            BodyMetrics bodyMetrics = list.get(i);

            highList.add(bodyMetrics.getHypertensionHigh());
            lowList.add(bodyMetrics.getHypotensionLow());

            Date date = bodyMetrics.getMeasurementDate();
            DateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
            String result = dateFormat.format(date);
            dateList.add(result);
        }

        Map map = new HashMap();
        map.put("high", highList);
        map.put("low", lowList);
        map.put("date", dateList);
        log.debug("<========getLegacyMetrics(),map:{}", map);
        return map;
    }
}