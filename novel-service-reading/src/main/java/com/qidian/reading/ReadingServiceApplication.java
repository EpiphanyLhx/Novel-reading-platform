package com.qidian.reading;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;

@EnableDiscoveryClient
@SpringBootApplication(scanBasePackages = "com.qidian")
@MapperScan("com.qidian.reading.mapper")
@EnableFeignClients
public class ReadingServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(ReadingServiceApplication.class, args);
    }
}
