package com.copyctrl.campus.portal;

import cn.hutool.core.util.ArrayUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.copyctrl.campus.common.constant.RedisConstant;
import com.copyctrl.campus.common.domain.User;
import com.copyctrl.campus.portal.dto.DynamicDTO;
import com.copyctrl.model.CampComment;
import com.copyctrl.model.CampUser;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ZSetOperations;

import java.util.Date;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@SpringBootTest
class CampusPortalApplicationTests {


    @Autowired
    StringRedisTemplate redisTemplate;
    @Autowired
    private ApplicationContext applicationContext;
    @Test
    void beanExchangeTest() {
        CampUser user1=new CampUser();
        user1.setOpenid("1jskahui213nskjh");
        user1.setId(1);
        user1.setName("测试");
        user1.setLevel(10);
        user1.setScore(1000);
        user1.setCreateTime(new Date());

        String jsonStr = JSONUtil.toJsonStr(user1);

        User user2 = JSONUtil.toBean(jsonStr, User.class);
        System.out.println(user2);
    }

    @Test
    void getJson() {
        CampComment comment=new CampComment();
        comment.setCreateTime(new Date());
        comment.setBody("这篇文章可以，挺好看的，已关注，期待更新");
        comment.setTextId(1);
        comment.setType(0);
        comment.setUser("2");
        System.out.println(JSONUtil.toJsonStr(comment));
    }


    @Test
    void contextLoads() {
        System.out.println(applicationContext.getBean("jdk.proxy2.$Proxy102"));
    }

    @Test
    void zsetTest() {
        Set<ZSetOperations.TypedTuple<String>> typedTuples = redisTemplate.opsForZSet().rangeByScoreWithScores(RedisConstant.PASSAGE_ALL, 0, 0, 1, 10);
    }

    @Test
    void multiTest() {
        Set set=new LinkedHashSet();
        set.add("1");
        List list = redisTemplate.opsForHash().multiGet(RedisConstant.ID_OPENID, set);
        System.out.println(list);
    }

    @Test
    void exchangeTest() {
        String s1="[]";
        String[] split = StrUtil.removeAll(s1, '[', ']').split(",");
        for (String s : split) {
            System.out.println(s);
        }
    }

    @Test
    void exchangeTest2() {
        String s = redisTemplate.opsForValue().get(RedisConstant.DYNAMIC_KEY + 2);
        DynamicDTO dynamicDTO = JSONUtil.toBean(s, DynamicDTO.class);
        String[] pic = dynamicDTO.getPic();
        System.out.println(ArrayUtil.toString(pic));
    }

    @Test
    void aaa(){
        System.out.println(redisTemplate);
    }
}
