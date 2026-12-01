package com.shilaiyunzhuan.controller;

import com.shilaiyunzhuan.common.Api;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class HealthController {

    @GetMapping("/health")
    public Api<?> health() {
        return Api.ok(Map.of("status", "UP"));
    }

}