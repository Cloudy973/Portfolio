package com.neusoft.metricspro.controller;

import com.neusoft.metricspro.service.IWorkbenchService;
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
@RequestMapping("/workbench")
@CrossOrigin
public class WorkbenchController {

    @Autowired
    private IWorkbenchService service;

    @GetMapping("/overview")
    public Map getOverview() {
        log.debug("进入getOverview方法");
        Map map = service.getOverview();
        log.debug("退出getOverview方法，查询结果是：{}", map);
        return map;
    }

    @GetMapping("/residents")
    public List getResidents() {
        log.debug("进入getResidents方法");
        List list = service.getResidentRows();
        log.debug("退出getResidents方法，条数：{}", list.size());
        return list;
    }

    @GetMapping("/todos")
    public List getTodos() {
        log.debug("进入getTodos方法");
        List list = service.getTodos();
        log.debug("退出getTodos方法，条数：{}", list.size());
        return list;
    }

    @GetMapping("/alerts")
    public List getAlerts() {
        log.debug("进入getAlerts方法");
        List list = service.getAlerts();
        log.debug("退出getAlerts方法，条数：{}", list.size());
        return list;
    }

    @PostMapping("/alerts/{alertId}/handle")
    public Map handleAlert(@PathVariable Integer alertId, @RequestBody Map body) {
        log.debug("进入handleAlert方法，入口参数alertId:{}，参数：{}", alertId, body);
        Map map = service.handleAlert(alertId, body);
        log.debug("退出handleAlert方法，结果：{}", map);
        return map;
    }
}
