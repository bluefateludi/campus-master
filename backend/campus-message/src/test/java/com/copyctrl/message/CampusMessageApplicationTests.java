package com.copyctrl.message;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.redis.core.StringRedisTemplate;


@SpringBootTest
class CampusMessageApplicationTests {

    @Autowired
    StringRedisTemplate template;
    @Test
    void contextLoads() {
        System.out.println(template);
    }
    @Test
    void name() {
        System.out.println(1);
    }
}
