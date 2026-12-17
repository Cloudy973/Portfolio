package com.neusoft.metricspro.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.neusoft.metricspro.dao.IFollowupRecordMapper;
import com.neusoft.metricspro.dao.IFollowupTaskMapper;
import com.neusoft.metricspro.dao.IInterventionPlanMapper;
import com.neusoft.metricspro.dao.IPlanSectionMapper;
import com.neusoft.metricspro.dao.IResidentMapper;
import com.neusoft.metricspro.entity.FollowupRecord;
import com.neusoft.metricspro.entity.FollowupTask;
import com.neusoft.metricspro.entity.InterventionPlan;
import com.neusoft.metricspro.entity.PlanSection;
import com.neusoft.metricspro.entity.Resident;
import com.neusoft.metricspro.service.IInterventionService;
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
public class InterventionServiceImpl implements IInterventionService {

    @Autowired
    private IInterventionPlanMapper planMapper;

    @Autowired
    private IPlanSectionMapper sectionMapper;

    @Autowired
    private IFollowupRecordMapper recordMapper;

    @Autowired
    private IFollowupTaskMapper taskMapper;

    @Autowired
    private IResidentMapper residentMapper;

    @Override
    public Map getPlan(Integer residentId) {
        QueryWrapper planWrapper = new QueryWrapper();
        planWrapper.eq("resident_id", residentId);
        planWrapper.orderByDesc("effective_date");
        List<InterventionPlan> plans = planMapper.selectList(planWrapper);
        if (plans.isEmpty()) {
            return null;
        }
        InterventionPlan plan = plans.get(0);
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");

        Map result = new HashMap();
        result.put("id", plan.getId());
        result.put("templateName", plan.getTemplateName());
        result.put("version", plan.getVersion());
        result.put("effectiveDate", plan.getEffectiveDate() == null ? "" : dateFormat.format(plan.getEffectiveDate()));
        result.put("doctor", plan.getDoctor());
        result.put("status", plan.getStatus());

        QueryWrapper sectionWrapper = new QueryWrapper();
        sectionWrapper.eq("plan_id", plan.getId());
        sectionWrapper.orderByAsc("id");
        List<PlanSection> sections = sectionMapper.selectList(sectionWrapper);

        List groups = new ArrayList();
        String current = null;
        Map group = null;
        for (int i = 0; i < sections.size(); i++) {
            PlanSection section = sections.get(i);
            if (current == null || !current.equals(section.getSection())) {
                current = section.getSection();
                group = new HashMap();
                group.put("section", current);
                group.put("items", new ArrayList());
                groups.add(group);
            }
            List items = (List) group.get("items");
            items.add(section.getContent());
        }
        result.put("sections", groups);
        return result;
    }

    @Override
    public List getFollowups(Integer residentId) {
        QueryWrapper queryWrapper = new QueryWrapper();
        queryWrapper.eq("resident_id", residentId);
        queryWrapper.orderByDesc("followup_time");
        List<FollowupRecord> records = recordMapper.selectList(queryWrapper);

        SimpleDateFormat dateFormat = new SimpleDateFormat("MM-dd");
        SimpleDateFormat fullFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm");
        List result = new ArrayList();
        for (int i = 0; i < records.size(); i++) {
            FollowupRecord record = records.get(i);
            Map row = new HashMap();
            row.put("id", record.getId());
            row.put("time", record.getFollowupTime() == null ? "" : dateFormat.format(record.getFollowupTime()));
            row.put("fullTime", record.getFollowupTime() == null ? "" : fullFormat.format(record.getFollowupTime()));
            row.put("seq", record.getSeq());
            row.put("way", record.getWay());
            row.put("doctor", record.getDoctor());
            row.put("symptom", record.getSymptom());
            row.put("bp", record.getBp());
            row.put("bpAvg", record.getBpAvg());
            row.put("medication", record.getMedication());
            row.put("adverse", record.getAdverse());
            row.put("lifestyle", record.getLifestyle());
            row.put("conclusion", record.getConclusion());
            row.put("action", record.getAction());
            row.put("result", record.getResult());
            result.add(row);
        }
        return result;
    }

    @Override
    public List getTasks(Integer residentId) {
        QueryWrapper queryWrapper = new QueryWrapper();
        queryWrapper.eq("resident_id", residentId);
        queryWrapper.ne("status", "已完成");
        queryWrapper.orderByAsc("task_time");
        List<FollowupTask> tasks = taskMapper.selectList(queryWrapper);

        SimpleDateFormat fullFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm");
        List result = new ArrayList();
        for (int i = 0; i < tasks.size(); i++) {
            FollowupTask task = tasks.get(i);
            Map row = new HashMap();
            row.put("id", task.getId());
            row.put("time", task.getTaskTime() == null ? "" : fullFormat.format(task.getTaskTime()));
            row.put("type", task.getTaskType());
            row.put("content", task.getContent());
            row.put("status", task.getStatus());
            result.add(row);
        }
        return result;
    }

    @Override
    public Map getAdherence(Integer residentId) {
        QueryWrapper queryWrapper = new QueryWrapper();
        queryWrapper.eq("resident_id", residentId);
        List<FollowupRecord> records = recordMapper.selectList(queryWrapper);

        int pass = 0;
        for (int i = 0; i < records.size(); i++) {
            if ("达标".equals(records.get(i).getResult())) {
                pass++;
            }
        }
        Map map = new HashMap();
        map.put("followupTotal", records.size());
        map.put("followupPass", pass);
        map.put("followupRate", records.isEmpty() ? 0 : Math.round(pass * 100.0 / records.size()));
        return map;
    }

    @Override
    public Map updatePlan(Integer residentId, Map body) {
        QueryWrapper planWrapper = new QueryWrapper();
        planWrapper.eq("resident_id", residentId);
        planWrapper.orderByDesc("effective_date");
        List<InterventionPlan> plans = planMapper.selectList(planWrapper);
        if (plans.isEmpty()) {
            return null;
        }
        InterventionPlan plan = plans.get(0);

        QueryWrapper delWrapper = new QueryWrapper();
        delWrapper.eq("plan_id", plan.getId());
        sectionMapper.delete(delWrapper);

        List sections = (List) body.get("sections");
        if (sections != null) {
            for (int i = 0; i < sections.size(); i++) {
                Map section = (Map) sections.get(i);
                List items = (List) section.get("items");
                if (items == null) {
                    continue;
                }
                for (int j = 0; j < items.size(); j++) {
                    PlanSection entity = new PlanSection();
                    entity.setPlanId(plan.getId());
                    entity.setSection(String.valueOf(section.get("section")));
                    entity.setSortNo(j + 1);
                    entity.setContent(String.valueOf(items.get(j)));
                    sectionMapper.insert(entity);
                }
            }
        }
        return getPlan(residentId);
    }

    @Override
    public Map createFollowup(Map body) {
        Integer residentId = Integer.valueOf(String.valueOf(body.get("residentId")));
        FollowupRecord record = new FollowupRecord();
        record.setResidentId(residentId);
        record.setPlanId(body.get("planId") == null ? null : Integer.valueOf(String.valueOf(body.get("planId"))));
        record.setWay(body.get("way") == null ? "" : String.valueOf(body.get("way")));
        record.setFollowupTime(parseTime(body.get("followupTime")));
        record.setDoctor(body.get("doctor") == null ? "" : String.valueOf(body.get("doctor")));
        record.setSymptom(body.get("symptom") == null ? "" : String.valueOf(body.get("symptom")));
        record.setBp(body.get("bp") == null ? "" : String.valueOf(body.get("bp")));
        record.setBpAvg(body.get("bpAvg") == null ? "" : String.valueOf(body.get("bpAvg")));
        record.setMedication(body.get("medication") == null ? "" : String.valueOf(body.get("medication")));
        record.setAdverse(body.get("adverse") == null ? "" : String.valueOf(body.get("adverse")));
        record.setLifestyle(body.get("lifestyle") == null ? "" : String.valueOf(body.get("lifestyle")));
        record.setConclusion(body.get("conclusion") == null ? "" : String.valueOf(body.get("conclusion")));
        record.setAction(body.get("action") == null ? "" : String.valueOf(body.get("action")));
        record.setResult(body.get("result") == null ? "" : String.valueOf(body.get("result")));

        QueryWrapper countWrapper = new QueryWrapper();
        countWrapper.eq("resident_id", residentId);
        Long count = recordMapper.selectCount(countWrapper);
        record.setSeq(count.intValue() + 1);
        recordMapper.insert(record);

        Resident resident = residentMapper.selectById(residentId);
        if (resident != null) {
            resident.setLastFollowupDate(record.getFollowupTime());
            residentMapper.updateById(resident);
        }

        Object nextTime = body.get("nextTime");
        if (nextTime != null && !String.valueOf(nextTime).isEmpty()) {
            FollowupTask task = new FollowupTask();
            task.setResidentId(residentId);
            task.setTaskTime(parseTime(nextTime));
            task.setTaskType("随访");
            task.setContent("随访跟进：" + (resident == null ? "" : resident.getName()));
            task.setStatus("待办");
            taskMapper.insert(task);
        }

        Map map = new HashMap();
        map.put("id", record.getId());
        map.put("seq", record.getSeq());
        return map;
    }

    private Date parseTime(Object value) {
        if (value == null || String.valueOf(value).isEmpty()) {
            return new Date();
        }
        String text = String.valueOf(value).replace("T", " ");
        String[] patterns = {"yyyy-MM-dd HH:mm:ss", "yyyy-MM-dd HH:mm", "yyyy-MM-dd"};
        for (int i = 0; i < patterns.length; i++) {
            try {
                return new SimpleDateFormat(patterns[i]).parse(text);
            } catch (Exception e) {
                // try next pattern
            }
        }
        return new Date();
    }
}
