package com.acglive;

import org.springframework.amqp.rabbit.annotation.EnableRabbit;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

/**
 * @author cgc
 * @date 2024/12/21
 * @description:
 */
@EnableRabbit
@EnableFeignClients
@SpringBootApplication
public class ACGLiveResourceApplication {
    public static void main(String[] args) {
        SpringApplication.run(ACGLiveResourceApplication.class, args);
    }
}
