package com.neusoft.metricspro.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.neusoft.metricspro.dao.IAlertMapper;
import com.neusoft.metricspro.dao.IFollowupRecordMapper;
import com.neusoft.metricspro.dao.IFollowupTaskMapper;
import com.neusoft.metricspro.dao.IHealthReportMapper;
import com.neusoft.metricspro.dao.IInterventionPlanMapper;
import com.neusoft.metricspro.dao.ILifestyleMapper;
import com.neusoft.metricspro.dao.IPlanSectionMapper;
import com.neusoft.metricspro.dao.IResidentChangeLogMapper;
import com.neusoft.metricspro.dao.IResidentMapper;
import com.neusoft.metricspro.dao.IVitalRecordMapper;
import com.neusoft.metricspro.entity.Alert;
import com.neusoft.metricspro.entity.FollowupRecord;
import com.neusoft.metricspro.entity.FollowupTask;
import com.neusoft.metricspro.entity.HealthReport;
import com.neusoft.metricspro.entity.InterventionPlan;
import com.neusoft.metricspro.entity.Lifestyle;
import com.neusoft.metricspro.entity.PlanSection;
import com.neusoft.metricspro.entity.Resident;
import com.neusoft.metricspro.entity.ResidentChangeLog;
import com.neusoft.metricspro.entity.VitalRecord;
import com.neusoft.metricspro.service.IResidentService;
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
public class ResidentServiceImpl implements IResidentService {

    @Autowired
    private IResidentMapper residentMapper;

    @Autowired
    private IVitalRecordMapper vitalMapper;

    @Autowired
    private IHealthReportMapper reportMapper;

    @Autowired
    private IFollowupRecordMapper followupMapper;

    @Autowired
    private IFollowupTaskMapper taskMapper;

    @Autowired
    private IInterventionPlanMapper planMapper;

    @Autowired
    private IPlanSectionMapper sectionMapper;

    @Autowired
    private ILifestyleMapper lifestyleMapper;

    @Autowired
    private IAlertMapper alertMapper;

    @Autowired
    private IResidentChangeLogMapper changeLogMapper;

    @Override
    public Map getProfile(Integer residentId) {
        Resident resident = residentMapper.selectById(residentId);
        if (resident == null) {
            return null;
        }
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
        Map map = new HashMap();
        map.put("id", resident.getId());
        map.put("residentNo", resident.getResidentNo());
        map.put("name", resident.getName());
        map.put("gender", resident.getGender());
        map.put("birthDate", resident.getBirthDate() == null ? "" : dateFormat.format(resident.getBirthDate()));
        map.put("idCard", resident.getIdCard());
        map.put("phone", resident.getPhone());
        map.put("nation", resident.getNation());
        map.put("address", resident.getAddress());
        map.put("occupation", resident.getOccupation());
        map.put("education", resident.getEducation());
        map.put("maritalStatus", resident.getMaritalStatus());
        map.put("insuranceType", resident.getInsuranceType());
        map.put("riskLevel", resident.getRiskLevel());
        map.put("diseaseSummary", resident.getDiseaseSummary());
        map.put("signed", resident.getSigned());
        map.put("status", resident.getStatus());
        map.put("lastBp", resident.getLastBp());
        map.put("lastFollowupDate", resident.getLastFollowupDate() == null
                ? "" : dateFormat.format(resident.getLastFollowupDate()));
        map.put("updatedAt", resident.getUpdatedAt() == null
                ? "" : new SimpleDateFormat("yyyy-MM-dd HH:mm").format(resident.getUpdatedAt()));

        map.put("vitals", getLatestVitals(residentId));

        QueryWrapper alertWrapper = new QueryWrapper();
        alertWrapper.eq("resident_id", residentId);
        alertWrapper.eq("status", "待处置");
        map.put("alertCount", alertMapper.selectCount(alertWrapper));

        QueryWrapper taskWrapper = new QueryWrapper();
        taskWrapper.eq("resident_id", residentId);
        taskWrapper.ne("status", "已完成");
        taskWrapper.orderByAsc("task_time");
        List<FollowupTask> tasks = taskMapper.selectList(taskWrapper);
        if (tasks.isEmpty()) {
            map.put("nextTask", "");
        } else {
            FollowupTask task = tasks.get(0);
            map.put("nextTask", new SimpleDateFormat("yyyy-MM-dd HH:mm").format(task.getTaskTime()));
        }
        return map;
    }

    private List getLatestVitals(Integer residentId) {
        String[] indicators = {"bp_sys", "bp_dia", "glucose", "hba1c", "ldl", "weight"};
        String[] labels = {"血压", "舒张压", "空腹血糖", "HbA1c", "LDL-C", "体重"};
        List result = new ArrayList();
        for (int i = 0; i < indicators.length; i++) {
            QueryWrapper queryWrapper = new QueryWrapper();
            queryWrapper.eq("resident_id", residentId);
            queryWrapper.eq("indicator", indicators[i]);
            queryWrapper.orderByDesc("measured_at");
            Page page = new Page(1, 1);
            page = vitalMapper.selectPage(page, queryWrapper);
            List<VitalRecord> list = page.getRecords();
            if (list.isEmpty()) {
                continue;
            }
            VitalRecord record = list.get(0);
            Map row = new HashMap();
            if ("bp_sys".equals(indicators[i])) {
                row.put("label", "血压");
                row.put("value", record.getValue().intValue() + "/" + getValue(residentId, "bp_dia"));
                row.put("unit", "mmHg");
            } else if ("bp_dia".equals(indicators[i])) {
                continue;
            } else {
                row.put("label", labels[i]);
                row.put("value", record.getValue());
                row.put("unit", record.getUnit());
            }
            row.put("measuredAt", new SimpleDateFormat("yyyy-MM-dd").format(record.getMeasuredAt()));
            result.add(row);
        }
        return result;
    }

    private String getValue(Integer residentId, String indicator) {
        QueryWrapper queryWrapper = new QueryWrapper();
        queryWrapper.eq("resident_id", residentId);
        queryWrapper.eq("indicator", indicator);
        queryWrapper.orderByDesc("measured_at");
        Page page = new Page(1, 1);
        page = vitalMapper.selectPage(page, queryWrapper);
        List<VitalRecord> list = page.getRecords();
        if (list.isEmpty()) {
            return "-";
        }
        return String.valueOf(list.get(0).getValue().intValue());
    }

    @Override
    public Map updateProfile(Integer residentId, Map body) {
        Resident resident = residentMapper.selectById(residentId);
        if (resident == null) {
            return null;
        }
        String operator = body.get("operator") == null ? "张医生" : String.valueOf(body.get("operator"));
        String reason = body.get("changeReason") == null ? "" : String.valueOf(body.get("changeReason"));

        String name = body.get("name") == null ? resident.getName() : String.valueOf(body.get("name"));
        if (!String.valueOf(resident.getName()).equals(name)) {
            logChange(residentId, "name", "姓名", resident.getName(), name, operator, reason);
        }
        resident.setName(name);

        String phone = body.get("phone") == null ? resident.getPhone() : String.valueOf(body.get("phone"));
        if (!String.valueOf(resident.getPhone()).equals(phone)) {
            logChange(residentId, "phone", "手机号", resident.getPhone(), phone, operator, reason);
        }
        resident.setPhone(phone);

        String address = body.get("address") == null ? resident.getAddress() : String.valueOf(body.get("address"));
        if (!String.valueOf(resident.getAddress()).equals(address)) {
            logChange(residentId, "address", "现住址", resident.getAddress(), address, operator, reason);
        }
        resident.setAddress(address);

        String occupation = body.get("occupation") == null ? resident.getOccupation() : String.valueOf(body.get("occupation"));
        if (!String.valueOf(resident.getOccupation()).equals(occupation)) {
            logChange(residentId, "occupation", "职业", resident.getOccupation(), occupation, operator, reason);
        }
        resident.setOccupation(occupation);

        String education = body.get("education") == null ? resident.getEducation() : String.valueOf(body.get("education"));
        if (!String.valueOf(resident.getEducation()).equals(education)) {
            logChange(residentId, "education", "文化程度", resident.getEducation(), education, operator, reason);
        }
        resident.setEducation(education);

        String maritalStatus = body.get("maritalStatus") == null ? resident.getMaritalStatus() : String.valueOf(body.get("maritalStatus"));
        if (!String.valueOf(resident.getMaritalStatus()).equals(maritalStatus)) {
            logChange(residentId, "maritalStatus", "婚姻状况", resident.getMaritalStatus(), maritalStatus, operator, reason);
        }
        resident.setMaritalStatus(maritalStatus);

        String insuranceType = body.get("insuranceType") == null ? resident.getInsuranceType() : String.valueOf(body.get("insuranceType"));
        if (!String.valueOf(resident.getInsuranceType()).equals(insuranceType)) {
            logChange(residentId, "insuranceType", "医保类型", resident.getInsuranceType(), insuranceType, operator, reason);
        }
        resident.setInsuranceType(insuranceType);

        residentMapper.updateById(resident);
        return getProfile(residentId);
    }

    private void logChange(Integer residentId, String fieldName, String fieldLabel, String oldValue,
                           String newValue, String operator, String reason) {
        ResidentChangeLog log = new ResidentChangeLog();
        log.setResidentId(residentId);
        log.setFieldName(fieldName);
        log.setFieldLabel(fieldLabel);
        log.setOldValue(oldValue == null ? "" : oldValue);
        log.setNewValue(newValue == null ? "" : newValue);
        log.setOperator(operator);
        log.setChangeReason(reason);
        log.setChangedAt(new Date());
        changeLogMapper.insert(log);
    }

    @Override
    public List getChanges(Integer residentId) {
        QueryWrapper queryWrapper = new QueryWrapper();
        queryWrapper.eq("resident_id", residentId);
        queryWrapper.orderByDesc("id");
        List<ResidentChangeLog> logs = changeLogMapper.selectList(queryWrapper);

        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm");
        List result = new ArrayList();
        for (int i = 0; i < logs.size(); i++) {
            ResidentChangeLog item = logs.get(i);
            Map row = new HashMap();
            row.put("id", item.getId());
            row.put("fieldLabel", item.getFieldLabel());
            row.put("oldValue", item.getOldValue());
            row.put("newValue", item.getNewValue());
            row.put("operator", item.getOperator());
            row.put("changeReason", item.getChangeReason());
            row.put("changedAt", item.getChangedAt() == null ? "" : dateFormat.format(item.getChangedAt()));
            result.add(row);
        }
        return result;
    }

    @Override
    public List getDiseases(Integer residentId) {
        Resident resident = residentMapper.selectById(residentId);
        List result = new ArrayList();
        if (resident == null || resident.getDiseaseSummary() == null) {
            return result;
        }
        String[] diseases = resident.getDiseaseSummary().split("·");
        for (int i = 0; i < diseases.length; i++) {
            Map row = new HashMap();
            row.put("name", diseases[i].trim());
            row.put("date", "");
            row.put("hospital", "城东社区卫生服务中心");
            row.put("status", "活动");
            result.add(row);
        }
        return result;
    }

    @Override
    public List getMedications(Integer residentId) {
        List result = new ArrayList();
        QueryWrapper planWrapper = new QueryWrapper();
        planWrapper.eq("resident_id", residentId);
        List<InterventionPlan> plans = planMapper.selectList(planWrapper);
        if (plans.isEmpty()) {
            return result;
        }
        Integer planId = plans.get(0).getId();

        QueryWrapper sectionWrapper = new QueryWrapper();
        sectionWrapper.eq("plan_id", planId);
        sectionWrapper.eq("section", "用药计划");
        sectionWrapper.orderByAsc("sort_no");
        List<PlanSection> sections = sectionMapper.selectList(sectionWrapper);
        for (int i = 0; i < sections.size(); i++) {
            Map row = new HashMap();
            row.put("content", sections.get(i).getContent());
            result.add(row);
        }
        return result;
    }

    @Override
    public Map getLifestyle(Integer residentId) {
        QueryWrapper queryWrapper = new QueryWrapper();
        queryWrapper.eq("resident_id", residentId);
        queryWrapper.orderByDesc("assessed_at");
        Page page = new Page(1, 1);
        page = lifestyleMapper.selectPage(page, queryWrapper);
        List<Lifestyle> list = page.getRecords();
        if (list.isEmpty()) {
            return null;
        }
        Lifestyle lifestyle = list.get(0);
        Map map = new HashMap();
        map.put("smoking", lifestyle.getSmoking());
        map.put("drinking", lifestyle.getDrinking());
        map.put("diet", lifestyle.getDiet());
        map.put("exercise", lifestyle.getExercise());
        map.put("sleep", lifestyle.getSleep());
        map.put("mental", lifestyle.getMental());
        map.put("assessedAt", lifestyle.getAssessedAt() == null
                ? "" : new SimpleDateFormat("yyyy-MM-dd HH:mm").format(lifestyle.getAssessedAt()));
        return map;
    }

    @Override
    public List getReports(Integer residentId) {
        QueryWrapper queryWrapper = new QueryWrapper();
        queryWrapper.eq("resident_id", residentId);
        queryWrapper.orderByDesc("report_date");
        List<HealthReport> reports = reportMapper.selectList(queryWrapper);

        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
        List result = new ArrayList();
        for (int i = 0; i < reports.size(); i++) {
            HealthReport report = reports.get(i);
            Map row = new HashMap();
            row.put("id", report.getId());
            row.put("date", report.getReportDate() == null ? "" : dateFormat.format(report.getReportDate()));
            row.put("type", report.getReportType());
            row.put("org", report.getOrg());
            row.put("status", report.getStatus());
            result.add(row);
        }
        return result;
    }

    @Override
    public List getFollowups(Integer residentId) {
        QueryWrapper queryWrapper = new QueryWrapper();
        queryWrapper.eq("resident_id", residentId);
        queryWrapper.orderByDesc("followup_time");
        List<FollowupRecord> records = followupMapper.selectList(queryWrapper);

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
}
