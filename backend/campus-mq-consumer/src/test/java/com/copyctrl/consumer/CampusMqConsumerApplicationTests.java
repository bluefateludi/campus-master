package com.copyctrl.consumer;

import com.copyctrl.consumer.utils.MysqlUtil;
import com.copyctrl.mapper.CampCommentMapper;
import com.copyctrl.model.CampComment;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;

import java.util.Date;

@SpringBootTest
class CampusMqConsumerApplicationTests {

    @Autowired
    private ApplicationContext applicationContext;

    @Autowired
    CampCommentMapper campCommentMapper;;
    @Autowired
    MysqlUtil util;
    @Test
    void contextLoads() {
        for (String beanDefinitionName : applicationContext.getBeanDefinitionNames()) {
            System.out.println(applicationContext.getBean(beanDefinitionName));
        }
    }

    @Test
    void addtest(){
        CampComment comment=new CampComment();
        comment.setType(1);
        comment.setBody("!23123");
        comment.setTextId(1);
        comment.setCreateTime(new Date());
        System.out.println(campCommentMapper);
//        System.out.println(campCommentMapper.insert(comment));
    }

}
