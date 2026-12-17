package com.neusoft.metricspro.controller;

import com.neusoft.metricspro.service.IBodyMetricsService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/bodyMetrics")
@CrossOrigin
public class BodyMetricsController {

    @Autowired
    private IBodyMetricsService service;

    @GetMapping("/getMetrics/{userId}/{days}")
    public Map getBodyMetrics(@PathVariable String userId, @PathVariable Integer days) {
        log.debug("进入getBodyMetrics方法，入口参数userId:{},days:{}", userId, days);
        if (days == null) {
            days = 14;
        }
        Map map = service.getBodyMetrics(userId, days);
        log.debug("退出getBodyMetrics方法，查询结果是：{}", map);
        return map;
    }

    @GetMapping("/trend/{residentId}/{indicator}")
    public Map getTrend(@PathVariable String residentId, @PathVariable String indicator) {
        log.debug("进入getTrend方法，入口参数residentId:{},indicator:{}", residentId, indicator);
        Map map = service.getTrend(residentId, indicator);
        log.debug("退出getTrend方法，查询结果是：{}", map);
        return map;
    }

    @GetMapping("/assessment/{residentId}")
    public Map getAssessment(@PathVariable String residentId) {
        log.debug("进入getAssessment方法，入口参数residentId:{}", residentId);
        Map map = service.getBpAssessment(residentId, null);
        log.debug("退出getAssessment方法，查询结果是：{}", map);
        return map;
    }
}