package com.neusoft.metricspro.controller;

import com.neusoft.metricspro.service.IInterventionService;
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
@RequestMapping("/intervention")
@CrossOrigin
public class InterventionController {

    @Autowired
    private IInterventionService service;

    @GetMapping("/plan/{residentId}")
    public Map getPlan(@PathVariable Integer residentId) {
        log.debug("进入getPlan方法，入口参数residentId:{}", residentId);
        Map map = service.getPlan(residentId);
        log.debug("退出getPlan方法，查询结果是：{}", map);
        return map;
    }

    @GetMapping("/followups/{residentId}")
    public List getFollowups(@PathVariable Integer residentId) {
        log.debug("进入getFollowups方法，入口参数residentId:{}", residentId);
        List list = service.getFollowups(residentId);
        log.debug("退出getFollowups方法，条数：{}", list.size());
        return list;
    }

    @GetMapping("/tasks/{residentId}")
    public List getTasks(@PathVariable Integer residentId) {
        log.debug("进入getTasks方法，入口参数residentId:{}", residentId);
        List list = service.getTasks(residentId);
        log.debug("退出getTasks方法，条数：{}", list.size());
        return list;
    }

    @GetMapping("/adherence/{residentId}")
    public Map getAdherence(@PathVariable Integer residentId) {
        log.debug("进入getAdherence方法，入口参数residentId:{}", residentId);
        Map map = service.getAdherence(residentId);
        log.debug("退出getAdherence方法，查询结果是：{}", map);
        return map;
    }

    @PostMapping("/plan/{residentId}/update")
    public Map updatePlan(@PathVariable Integer residentId, @RequestBody Map body) {
        log.debug("进入updatePlan方法，入口参数residentId:{}，参数：{}", residentId, body);
        Map map = service.updatePlan(residentId, body);
        log.debug("退出updatePlan方法，结果：{}", map);
        return map;
    }

    @PostMapping("/followup")
    public Map createFollowup(@RequestBody Map body) {
        log.debug("进入createFollowup方法，参数：{}", body);
        Map map = service.createFollowup(body);
        log.debug("退出createFollowup方法，结果：{}", map);
        return map;
    }
}
