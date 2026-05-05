package com.example.schedule;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.example.schedule.mapper")
public class ScheduleBackendApplication {
    public static void main(String[] args) {
        SpringApplication.run(ScheduleBackendApplication.class, args);
    }
}
