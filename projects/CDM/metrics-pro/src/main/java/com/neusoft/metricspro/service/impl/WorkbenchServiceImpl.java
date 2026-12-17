package com.neusoft.metricspro.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.neusoft.metricspro.dao.IAlertMapper;
import com.neusoft.metricspro.dao.IFollowupTaskMapper;
import com.neusoft.metricspro.dao.IResidentMapper;
import com.neusoft.metricspro.dao.IVitalRecordMapper;
import com.neusoft.metricspro.entity.Alert;
import com.neusoft.metricspro.entity.FollowupTask;
import com.neusoft.metricspro.entity.Resident;
import com.neusoft.metricspro.entity.VitalRecord;
import com.neusoft.metricspro.service.IBodyMetricsService;
import com.neusoft.metricspro.service.IWorkbenchService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@Slf4j
public class WorkbenchServiceImpl implements IWorkbenchService {

    @Autowired
    private IResidentMapper residentMapper;

    @Autowired
    private IFollowupTaskMapper taskMapper;

    @Autowired
    private IAlertMapper alertMapper;

    @Autowired
    private IVitalRecordMapper vitalMapper;

    @Autowired
    private IBodyMetricsService bodyMetricsService;

    @Override
    public Map getOverview() {
        Map map = new HashMap();
        map.put("residentCount", residentMapper.selectCount(new QueryWrapper<Resident>()));
        map.put("redCount", residentMapper.selectCount(new QueryWrapper<Resident>().eq("risk_level", "红")));
        map.put("yellowCount", residentMapper.selectCount(new QueryWrapper<Resident>().eq("risk_level", "黄")));
        map.put("greenCount", residentMapper.selectCount(new QueryWrapper<Resident>().eq("risk_level", "绿")));

        map.put("taskCount", taskMapper.selectCount(new QueryWrapper<FollowupTask>().ne("status", "已完成")));
        map.put("overdueCount", getOverdueCount());
        map.put("alertCount", alertMapper.selectCount(new QueryWrapper<Alert>().eq("status", "待处置")));
        map.put("level1Count", alertMapper.selectCount(
                new QueryWrapper<Alert>().eq("status", "待处置").eq("level", "一级")));

        map.put("quarterRate", getTargetRate());
        log.debug("====>getOverview(),map:{}", map);
        return map;
    }

    private Long getOverdueCount() {
        QueryWrapper queryWrapper = new QueryWrapper();
        queryWrapper.ne("status", "已完成");
        queryWrapper.lt("task_time", new Date());
        return taskMapper.selectCount(queryWrapper);
    }

    private double getTargetRate() {
        List<Resident> residents = residentMapper.selectList(new QueryWrapper<Resident>());
        int total = 0;
        int target = 0;
        for (int i = 0; i < residents.size(); i++) {
            Resident resident = residents.get(i);
            Map assessment = bodyMetricsService.getBpAssessment(String.valueOf(resident.getId()), null);
            String status = String.valueOf(assessment.get("status"));
            if ("数据不足".equals(status)) {
                continue;
            }
            total++;
            if ("达标".equals(status)) {
                target++;
            }
        }
        if (total == 0) {
            return 0;
        }
        double rate = target * 100.0 / total;
        return Math.round(rate * 10) / 10.0;
    }

    private VitalRecord getLatest(Integer residentId, String indicator) {
        QueryWrapper queryWrapper = new QueryWrapper();
        queryWrapper.eq("resident_id", residentId);
        queryWrapper.eq("indicator", indicator);
        queryWrapper.orderByDesc("measured_at");
        Page page = new Page(1, 1);
        page = vitalMapper.selectPage(page, queryWrapper);
        List<VitalRecord> list = page.getRecords();
        if (list.isEmpty()) {
            return null;
        }
        return list.get(0);
    }

    @Override
    public List getResidentRows() {
        List<Resident> residents = residentMapper.selectList(new QueryWrapper<Resident>());
        SimpleDateFormat dateFormat = new SimpleDateFormat("MM-dd");
        List result = new ArrayList();
        for (int i = 0; i < residents.size(); i++) {
            Resident resident = residents.get(i);
            Map row = new HashMap();
            row.put("id", resident.getId());
            row.put("name", resident.getName());
            row.put("risk", resident.getRiskLevel());
            row.put("disease", resident.getDiseaseSummary());
            VitalRecord sys = getLatest(resident.getId(), "bp_sys");
            VitalRecord dia = getLatest(resident.getId(), "bp_dia");
            if (sys != null && dia != null) {
                row.put("bp", sys.getValue().intValue() + "/" + dia.getValue().intValue());
            } else {
                row.put("bp", resident.getLastBp());
            }
            row.put("lastVisit", resident.getLastFollowupDate() == null
                    ? "" : dateFormat.format(resident.getLastFollowupDate()));
            row.put("status", resident.getStatus());
            result.add(row);
        }
        return result;
    }

    @Override
    public List getTodos() {
        QueryWrapper queryWrapper = new QueryWrapper();
        queryWrapper.ne("status", "已完成");
        queryWrapper.orderByAsc("task_time");
        List<FollowupTask> tasks = taskMapper.selectList(queryWrapper);

        SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm");
        List result = new ArrayList();
        for (int i = 0; i < tasks.size(); i++) {
            FollowupTask task = tasks.get(i);
            Map row = new HashMap();
            row.put("id", task.getId());
            row.put("residentId", task.getResidentId());
            row.put("time", task.getTaskTime() == null ? "" : timeFormat.format(task.getTaskTime()));
            row.put("text", task.getContent());
            row.put("type", task.getTaskType());
            row.put("status", task.getStatus());
            row.put("overdue", task.getTaskTime() != null && task.getTaskTime().before(new Date()));
            result.add(row);
        }
        return result;
    }

    @Override
    public List getAlerts() {
        QueryWrapper queryWrapper = new QueryWrapper();
        queryWrapper.eq("status", "待处置");
        List<Alert> alerts = alertMapper.selectList(queryWrapper);

        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm");
        List result = new ArrayList();
        for (int i = 0; i < alerts.size(); i++) {
            Alert alert = alerts.get(i);
            Map row = new HashMap();
            row.put("id", alert.getId());
            row.put("residentId", alert.getResidentId());
            row.put("level", alert.getLevel());
            row.put("title", alert.getTitle());
            row.put("detail", alert.getDetail());
            row.put("status", alert.getStatus());
            row.put("createdAt", alert.getCreatedAt() == null ? "" : dateFormat.format(alert.getCreatedAt()));
            result.add(row);
        }
        return result;
    }

    @Override
    public Map handleAlert(Integer alertId, Map body) {
        Alert alert = alertMapper.selectById(alertId);
        if (alert == null) {
            return null;
        }
        alert.setStatus("已处置");
        alert.setHandledAt(new Date());
        alert.setHandleAction(body.get("action") == null ? "" : String.valueOf(body.get("action")));
        alert.setHandleRemark(body.get("remark") == null ? "" : String.valueOf(body.get("remark")));
        alert.setHandler(body.get("handler") == null ? "张医生" : String.valueOf(body.get("handler")));
        alertMapper.updateById(alert);

        Map map = new HashMap();
        map.put("id", alert.getId());
        map.put("status", alert.getStatus());
        return map;
    }
}