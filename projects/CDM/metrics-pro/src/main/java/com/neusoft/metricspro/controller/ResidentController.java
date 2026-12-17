package com.neusoft.metricspro.controller;

import com.neusoft.metricspro.service.IResidentService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/residents")
@CrossOrigin
public class ResidentController {

    @Autowired
    private IResidentService service;

    @GetMapping("/{residentId}")
    public Map getProfile(@PathVariable Integer residentId) {
        log.debug("进入getProfile方法，入口参数residentId:{}", residentId);
        Map map = service.getProfile(residentId);
        log.debug("退出getProfile方法");
        return map;
    }

    @PostMapping("/{residentId}/update")
    public Map updateProfile(@PathVariable Integer residentId, @RequestBody Map body) {
        log.debug("进入updateProfile方法，入口参数residentId:{}，参数：{}", residentId, body);
        Map map = service.updateProfile(residentId, body);
        log.debug("退出updateProfile方法");
        return map;
    }

    @GetMapping("/{residentId}/diseases")
    public List getDiseases(@PathVariable Integer residentId) {
        log.debug("进入getDiseases方法，入口参数residentId:{}", residentId);
        List list = service.getDiseases(residentId);
        log.debug("退出getDiseases方法，条数：{}", list.size());
        return list;
    }

    @GetMapping("/{residentId}/medications")
    public List getMedications(@PathVariable Integer residentId) {
        log.debug("进入getMedications方法，入口参数residentId:{}", residentId);
        List list = service.getMedications(residentId);
        log.debug("退出getMedications方法，条数：{}", list.size());
        return list;
    }

    @GetMapping("/{residentId}/lifestyle")
    public Map getLifestyle(@PathVariable Integer residentId) {
        log.debug("进入getLifestyle方法，入口参数residentId:{}", residentId);
        Map map = service.getLifestyle(residentId);
        log.debug("退出getLifestyle方法");
        return map;
    }

    @GetMapping("/{residentId}/reports")
    public List getReports(@PathVariable Integer residentId) {
        log.debug("进入getReports方法，入口参数residentId:{}", residentId);
        List list = service.getReports(residentId);
        log.debug("退出getReports方法，条数：{}", list.size());
        return list;
    }

    @GetMapping("/{residentId}/followups")
    public List getFollowups(@PathVariable Integer residentId) {
        log.debug("进入getFollowups方法，入口参数residentId:{}", residentId);
        List list = service.getFollowups(residentId);
        log.debug("退出getFollowups方法，条数：{}", list.size());
        return list;
    }

    @GetMapping("/{residentId}/changes")
    public List getChanges(@PathVariable Integer residentId) {
        log.debug("进入getChanges方法，入口参数residentId:{}", residentId);
        List list = service.getChanges(residentId);
        log.debug("退出getChanges方法，条数：{}", list.size());
        return list;
    }
}
