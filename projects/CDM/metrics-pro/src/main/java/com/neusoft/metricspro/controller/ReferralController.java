package com.neusoft.metricspro.controller;

import com.neusoft.metricspro.service.IReferralService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/referral")
@CrossOrigin
public class ReferralController {

    @Autowired
    private IReferralService service;

    @GetMapping("/list")
    public List getReferralList() {
        log.debug("进入getReferralList方法");
        List list = service.getReferralList();
        log.debug("退出getReferralList方法，条数：{}", list.size());
        return list;
    }

    @GetMapping("/stats")
    public Map getStats() {
        log.debug("进入getStats方法");
        Map map = service.getStats();
        log.debug("退出getStats方法，查询结果是：{}", map);
        return map;
    }

    @GetMapping("/{id}")
    public Map getReferralDetail(@PathVariable Integer id) {
        log.debug("进入getReferralDetail方法，入口参数id:{}", id);
        Map map = service.getReferralDetail(id);
        log.debug("退出getReferralDetail方法");
        return map;
    }

    @GetMapping("/consultation/list")
    public List getConsultationList() {
        log.debug("进入getConsultationList方法");
        List list = service.getConsultationList();
        log.debug("退出getConsultationList方法，条数：{}", list.size());
        return list;
    }

    @GetMapping("/consultation/{id}")
    public Map getConsultationDetail(@PathVariable Integer id) {
        log.debug("进入getConsultationDetail方法，入口参数id:{}", id);
        Map map = service.getConsultationDetail(id);
        log.debug("退出getConsultationDetail方法");
        return map;
    }
}
