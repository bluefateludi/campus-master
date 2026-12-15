package com.copyctrl.campus.portal.service.Impl;

import cn.hutool.json.JSONUtil;
import com.copyctrl.campus.common.constant.RedisConstant;
import com.copyctrl.campus.portal.dto.DynamicDTO;
import com.copyctrl.mapper.CampDynamicMapper;
import com.copyctrl.model.CampDynamic;
import org.junit.jupiter.api.Test;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.DefaultTypedTuple;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CampusFeedTest {
    private final DynamicServiceImpl service = new DynamicServiceImpl();
    private final StringRedisTemplate redis = mock(StringRedisTemplate.class, RETURNS_DEEP_STUBS);
    private final String key = RedisConstant.DYNAMIC_KEY + "41";
    private final String mine = RedisConstant.DYNAMIC_USER_WRITE + "9";
    private final String feed = RedisConstant.DYNAMIC_USER_SAVE + "9";

    CampusFeedTest() {
        service.redisTemplate = redis;
        service.mapper = mock(CampDynamicMapper.class);
    }

    private CampDynamic post() {
        CampDynamic post = JSONUtil.toBean("{\"body\":\"只有文字\",\"pic\":[]}", CampDynamic.class);
        post.setUserId(9);
        post.setId(41);
        return post;
    }

    @Test
    void textIsReadableBeforeItAppearsInEitherFeedEvenWithoutFollowers() {
        CampDynamic post = post();
        when(service.mapper.insert(post)).thenReturn(1);
        when(redis.opsForSet().members(RedisConstant.USER_IS_FOLLOWED + "9")).thenReturn(Collections.emptySet());
        org.springframework.data.redis.core.ZSetOperations<String, String> indexes = redis.opsForZSet();
        doAnswer(invocation -> {
            verify(redis.opsForValue()).set(eq(key), argThat(json -> {
                DynamicDTO dto = JSONUtil.toBean(json, DynamicDTO.class);
                return "只有文字".equals(dto.getBody()) && dto.getPic().length == 0;
            }));
            return true;
        }).when(indexes).add(anyString(), eq("41"), anyDouble());
        assertEquals(1, service.addDynamic(post));
        verify(redis.opsForZSet()).add(eq(mine), eq("41"), anyDouble());
        verify(redis.opsForZSet()).add(eq(feed), eq("41"), anyDouble());
    }

    @Test
    void missingCachedBodyDoesNotMakeTextDisappear() {
        when(redis.opsForZSet().reverseRangeByScoreWithScores(mine, 0, 100, 0, 10))
                .thenReturn(Collections.singleton(new DefaultTypedTuple<>("41", 50D)));
        when(service.mapper.selectByPrimaryKey(41)).thenReturn(post());
        when(redis.opsForValue().get(key)).thenReturn(null);
        java.util.List<DynamicDTO> posts = service.getDynamics(9, 0, 100L, 9).getList();
        assertEquals(1, posts.size(), "Text-only post missing from My posts");
        DynamicDTO result = posts.get(0);
        assertEquals("只有文字", result.getBody());
        assertArrayEquals(new String[0], result.getPic());
        verify(redis.opsForZSet(), never()).remove(mine, "41");
    }
}
