package com.copyctrl.admin;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication
@MapperScan("com.copyctrl.mapper")
@ComponentScan("com.copyctrl")
@EnableFeignClients(basePackages = "com.copyctrl.feignapi.client")
public class CampusAdminApplication {
    public static void main(String[] args) {
        SpringApplication.run(CampusAdminApplication.class, args);
    }

}
