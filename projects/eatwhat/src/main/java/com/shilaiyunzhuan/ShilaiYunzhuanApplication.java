package com.shilaiyunzhuan;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.mybatis.spring.annotation.MapperScan;

@SpringBootApplication
@MapperScan("com.shilaiyunzhuan.mapper")
public class ShilaiYunzhuanApplication {

    public static void main(String[] args) {
        SpringApplication.run(ShilaiYunzhuanApplication.class, args);
    }

}