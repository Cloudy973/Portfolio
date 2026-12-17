package com.neusoft.metricspro.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.neusoft.metricspro.dao.*;
import com.neusoft.metricspro.entity.*;
import com.neusoft.metricspro.service.IReferralService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.text.SimpleDateFormat;
import java.util.*;

@Service
@Slf4j
public class ReferralServiceImpl implements IReferralService {

    @Autowired
    private IReferralMapper referralMapper;

    @Autowired
    private IConsultationMapper consultationMapper;

    @Autowired
    private IResidentMapper residentMapper;

    @Autowired
    private IVitalRecordMapper vitalMapper;

    @Autowired
    private IHealthReportMapper reportMapper;

    @Autowired
    private IInterventionPlanMapper planMapper;

    @Autowired
    private IPlanSectionMapper sectionMapper;

    @Autowired
    private IFollowupRecordMapper followupMapper;

    @Override
    public List getReferralList() {
        QueryWrapper queryWrapper = new QueryWrapper();
        queryWrapper.orderByDesc("apply_time");
        List<Referral> referrals = referralMapper.selectList(queryWrapper);

        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm");
        List result = new ArrayList();
        for (int i = 0; i < referrals.size(); i++) {
            Referral referral = referrals.get(i);
            Resident resident = residentMapper.selectById(referral.getResidentId());
            Map row = new HashMap();
            row.put("id", referral.getId());
            row.put("referralNo", referral.getReferralNo());
            row.put("residentId", referral.getResidentId());
            row.put("residentName", resident == null ? "" : resident.getName());
            row.put("targetOrg", referral.getTargetOrg());
            row.put("targetDept", referral.getTargetDept());
            row.put("urgency", referral.getUrgency());
            row.put("status", referral.getStatus());
            row.put("applyTime", referral.getApplyTime() == null ? "" : dateFormat.format(referral.getApplyTime()));
            result.add(row);
        }
        return result;
    }

    @Override
    public Map getReferralDetail(Integer id) {
        Referral referral = referralMapper.selectById(id);
        if (referral == null) {
            return null;
        }
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm");
        Resident resident = residentMapper.selectById(referral.getResidentId());

        Map map = new HashMap();
        map.put("id", referral.getId());
        map.put("referralNo", referral.getReferralNo());
        map.put("residentId", referral.getResidentId());
        map.put("residentName", resident == null ? "" : resident.getName());
        map.put("reason", referral.getReason());
        map.put("urgency", referral.getUrgency());
        map.put("targetOrg", referral.getTargetOrg());
        map.put("targetDept", referral.getTargetDept());
        map.put("measures", referral.getMeasures());
        map.put("status", referral.getStatus());
        map.put("applyDoctor", referral.getApplyDoctor());
        map.put("applyTime", formatDate(referral.getApplyTime(), dateFormat));
        map.put("receiveDoctor", referral.getReceiveDoctor());
        map.put("receiveTime", formatDate(referral.getReceiveTime(), dateFormat));
        map.put("replyConclusion", referral.getReplyConclusion());
        map.put("replyExam", referral.getReplyExam());
        map.put("replyAdvice", referral.getReplyAdvice());
        map.put("replyTime", formatDate(referral.getReplyTime(), dateFormat));
        map.put("returnTime", formatDate(referral.getReturnTime(), dateFormat));

        map.put("timeline", getTimeline(referral, dateFormat));
        map.put("packageData", getPackageData(referral.getResidentId(), dateFormat));
        return map;
    }

    private String formatDate(Date date, SimpleDateFormat dateFormat) {
        if (date == null) {
            return "";
        }
        return dateFormat.format(date);
    }

    private List getTimeline(Referral referral, SimpleDateFormat dateFormat) {
        List timeline = new ArrayList();

        Map receiveStep = new HashMap();
        receiveStep.put("status", "已接收");
        receiveStep.put("time", formatDate(referral.getReceiveTime(), dateFormat));
        receiveStep.put("doctor", referral.getReceiveDoctor());
        timeline.add(receiveStep);

        Map replyStep = new HashMap();
        replyStep.put("status", "已回写");
        replyStep.put("time", formatDate(referral.getReplyTime(), dateFormat));
        replyStep.put("doctor", referral.getReceiveDoctor());
        timeline.add(replyStep);

        Map returnStep = new HashMap();
        returnStep.put("status", "已回归");
        returnStep.put("time", formatDate(referral.getReturnTime(), dateFormat));
        returnStep.put("doctor", referral.getApplyDoctor());
        timeline.add(returnStep);

        return timeline;
    }

    /**
     * 系统自动打包的资料：近期体征、最近报告、用药清单、干预记录
     */
    private Map getPackageData(Integer residentId, SimpleDateFormat dateFormat) {
        Map packageData = new HashMap();

        QueryWrapper sysWrapper = new QueryWrapper();
        sysWrapper.eq("resident_id", residentId);
        sysWrapper.eq("indicator", "bp_sys");
        sysWrapper.orderByDesc("measured_at");
        Page sysPage = new Page(1, 5);
        sysPage = vitalMapper.selectPage(sysPage, sysWrapper);

        QueryWrapper diaWrapper = new QueryWrapper();
        diaWrapper.eq("resident_id", residentId);
        diaWrapper.eq("indicator", "bp_dia");
        diaWrapper.orderByDesc("measured_at");
        Page diaPage = new Page(1, 5);
        diaPage = vitalMapper.selectPage(diaPage, diaWrapper);

        List<VitalRecord> sysList = sysPage.getRecords();
        List<VitalRecord> diaList = diaPage.getRecords();
        List vitals = new ArrayList();
        for (int i = 0; i < sysList.size(); i++) {
            Map row = new HashMap();
            VitalRecord sys = sysList.get(i);
            row.put("date", new SimpleDateFormat("yyyy-MM-dd").format(sys.getMeasuredAt()));
            if (i < diaList.size()) {
                row.put("value", sys.getValue().intValue() + "/" + diaList.get(i).getValue().intValue());
            } else {
                row.put("value", String.valueOf(sys.getValue().intValue()));
            }
            vitals.add(row);
        }
        packageData.put("vitals", vitals);

        packageData.put("report", getLatestReport(residentId, dateFormat));
        packageData.put("medications", getMedications(residentId));
        packageData.put("followups", getRecentFollowups(residentId, dateFormat));
        return packageData;
    }

    private Map getLatestReport(Integer residentId, SimpleDateFormat dateFormat) {
        QueryWrapper queryWrapper = new QueryWrapper();
        queryWrapper.eq("resident_id", residentId);
        queryWrapper.orderByDesc("report_date");
        Page page = new Page(1, 1);
        page = reportMapper.selectPage(page, queryWrapper);
        List<HealthReport> reports = page.getRecords();
        if (reports.isEmpty()) {
            return null;
        }
        HealthReport report = reports.get(0);
        Map row = new HashMap();
        row.put("type", report.getReportType());
        row.put("org", report.getOrg());
        row.put("date", report.getReportDate() == null ? "" : dateFormat.format(report.getReportDate()));
        row.put("status", report.getStatus());
        return row;
    }

    private List getMedications(Integer residentId) {
        List result = new ArrayList();
        QueryWrapper planWrapper = new QueryWrapper();
        planWrapper.eq("resident_id", residentId);
        List<InterventionPlan> plans = planMapper.selectList(planWrapper);
        if (plans.isEmpty()) {
            return result;
        }
        QueryWrapper sectionWrapper = new QueryWrapper();
        sectionWrapper.eq("plan_id", plans.get(0).getId());
        sectionWrapper.eq("section", "用药计划");
        sectionWrapper.orderByAsc("id");
        List<PlanSection> sections = sectionMapper.selectList(sectionWrapper);
        for (int i = 0; i < sections.size(); i++) {
            result.add(sections.get(i).getContent());
        }
        return result;
    }

    private List getRecentFollowups(Integer residentId, SimpleDateFormat dateFormat) {
        QueryWrapper queryWrapper = new QueryWrapper();
        queryWrapper.eq("resident_id", residentId);
        queryWrapper.orderByDesc("followup_time");
        Page page = new Page(1, 3);
        page = followupMapper.selectPage(page, queryWrapper);
        List<FollowupRecord> records = page.getRecords();

        List result = new ArrayList();
        for (int i = 0; i < records.size(); i++) {
            FollowupRecord record = records.get(i);
            Map row = new HashMap();
            row.put("time", formatDate(record.getFollowupTime(), dateFormat));
            row.put("way", record.getWay());
            row.put("conclusion", record.getConclusion());
            row.put("action", record.getAction());
            result.add(row);
        }
        return result;
    }

    @Override
    public Map getStats() {
        Map map = new HashMap();
        map.put("waiting", referralMapper.selectCount(new QueryWrapper<Referral>().eq("status", "待接收")));
        map.put("received", referralMapper.selectCount(new QueryWrapper<Referral>().eq("status", "已接收")));
        map.put("replied", referralMapper.selectCount(new QueryWrapper<Referral>().eq("status", "已回写")));
        map.put("returned", referralMapper.selectCount(new QueryWrapper<Referral>().eq("status", "已回归")));
        map.put("total", referralMapper.selectCount(new QueryWrapper<Referral>()));

        map.put("consultWaiting", consultationMapper.selectCount(
                new QueryWrapper<Consultation>().eq("status", "待回复")));
        map.put("consultReplied", consultationMapper.selectCount(
                new QueryWrapper<Consultation>().eq("status", "已回复")));
        map.put("consultArchived", consultationMapper.selectCount(
                new QueryWrapper<Consultation>().eq("status", "已归档")));
        return map;
    }

    @Override
    public List getConsultationList() {
        QueryWrapper queryWrapper = new QueryWrapper();
        queryWrapper.orderByDesc("apply_time");
        List<Consultation> consultations = consultationMapper.selectList(queryWrapper);

        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm");
        List result = new ArrayList();
        for (int i = 0; i < consultations.size(); i++) {
            Consultation consultation = consultations.get(i);
            Resident resident = residentMapper.selectById(consultation.getResidentId());
            Map row = new HashMap();
            row.put("id", consultation.getId());
            row.put("consultNo", consultation.getConsultNo());
            row.put("residentId", consultation.getResidentId());
            row.put("residentName", resident == null ? "" : resident.getName());
            row.put("specialist", consultation.getSpecialist());
            row.put("specialistDept", consultation.getSpecialistDept());
            row.put("status", consultation.getStatus());
            row.put("applyTime", formatDate(consultation.getApplyTime(), dateFormat));
            row.put("deadlineTime", formatDate(consultation.getDeadlineTime(), dateFormat));
            result.add(row);
        }
        return result;
    }

    @Override
    public Map getConsultationDetail(Integer id) {
        Consultation consultation = consultationMapper.selectById(id);
        if (consultation == null) {
            return null;
        }
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm");
        Resident resident = residentMapper.selectById(consultation.getResidentId());

        Map map = new HashMap();
        map.put("id", consultation.getId());
        map.put("consultNo", consultation.getConsultNo());
        map.put("residentId", consultation.getResidentId());
        map.put("residentName", resident == null ? "" : resident.getName());
        map.put("question", consultation.getQuestion());
        map.put("applyDoctor", consultation.getApplyDoctor());
        map.put("applyTime", formatDate(consultation.getApplyTime(), dateFormat));
        map.put("specialist", consultation.getSpecialist());
        map.put("specialistDept", consultation.getSpecialistDept());
        map.put("deadlineTime", formatDate(consultation.getDeadlineTime(), dateFormat));
        map.put("status", consultation.getStatus());
        map.put("opinion", consultation.getOpinion());
        map.put("repliedTime", formatDate(consultation.getRepliedTime(), dateFormat));
        map.put("packageData", getPackageData(consultation.getResidentId(), dateFormat));
        return map;
    }
}