package com.acglive;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * @author cgc
 * @date 2024/12/21
 * @description:
 */
@EnableFeignClients
@EnableScheduling
@MapperScan(value = "com.acglive.mapper")
@SpringBootApplication
public class ACGLiveWebApplication {
    public static void main(String[] args) {
        SpringApplication.run(ACGLiveWebApplication.class, args);
    }
}
