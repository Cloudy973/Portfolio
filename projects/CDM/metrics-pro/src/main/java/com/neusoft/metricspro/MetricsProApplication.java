package com.neusoft.metricspro;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.neusoft.metricspro.dao")
public class MetricsProApplication {

    public static void main(String[] args) {
        SpringApplication.run(MetricsProApplication.class, args);
    }

}