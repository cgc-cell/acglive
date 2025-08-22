package com.acglive;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

/**
 * @author cgc
 * @date 2024/12/21
 * @description:
 */
@EnableFeignClients
@MapperScan(value = "com.acglive.mapper")
@SpringBootApplication
public class ACGLiveAdminApplication {
    public static void main(String[] args) {
        SpringApplication.run(ACGLiveAdminApplication.class, args);
    }
}
