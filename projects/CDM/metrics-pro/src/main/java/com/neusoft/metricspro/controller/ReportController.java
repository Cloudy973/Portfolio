package com.neusoft.metricspro.controller;

import com.neusoft.metricspro.service.IReportService;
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
@RequestMapping("/reports")
@CrossOrigin
public class ReportController {

    @Autowired
    private IReportService service;

    @GetMapping("/pending")
    public List getPending() {
        log.debug("进入getPending方法");
        List list = service.getPending();
        log.debug("退出getPending方法，条数：{}", list.size());
        return list;
    }

    @GetMapping("/{reportId}/items")
    public List getItems(@PathVariable Integer reportId) {
        log.debug("进入getItems方法，入口参数reportId:{}", reportId);
        List list = service.getItems(reportId);
        log.debug("退出getItems方法，条数：{}", list.size());
        return list;
    }

    @PostMapping("/{reportId}/status")
    public Map updateStatus(@PathVariable Integer reportId, @RequestBody Map body) {
        log.debug("进入updateStatus方法，入口参数reportId:{}，参数：{}", reportId, body);
        Map map = service.archiveReport(reportId, body);
        log.debug("退出updateStatus方法，结果：{}", map);
        return map;
    }

    @PostMapping("/{reportId}/items/update")
    public List updateItems(@PathVariable Integer reportId, @RequestBody Map body) {
        log.debug("进入updateItems方法，入口参数reportId:{}", reportId);
        List list = service.updateItems(reportId, body);
        log.debug("退出updateItems方法，条数：{}", list.size());
        return list;
    }
}
