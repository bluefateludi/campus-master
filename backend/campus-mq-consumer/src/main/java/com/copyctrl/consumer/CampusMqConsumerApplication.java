package com.copyctrl.consumer;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication
@ComponentScan("com.copyctrl")
@MapperScan(basePackages = {"com.copyctrl.mapper"})
public class CampusMqConsumerApplication {
    public static void main(String[] args) {
        SpringApplication.run(CampusMqConsumerApplication.class, args);
    }

}
