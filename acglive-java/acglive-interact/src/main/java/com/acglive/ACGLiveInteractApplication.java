package com.acglive;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.EnableAspectJAutoProxy;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * @author cgc
 * @date 2024/12/21
 * @description:
 */
@EnableFeignClients
@EnableScheduling
@MapperScan(value = "com.acglive.mapper")
@EnableAspectJAutoProxy(proxyTargetClass = true, exposeProxy = true)
@SpringBootApplication
public class ACGLiveInteractApplication {
    public static void main(String[] args) {
        SpringApplication.run(ACGLiveInteractApplication.class, args);
    }
}
