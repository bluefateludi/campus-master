package com.example.gateway.filter;

import cn.hutool.core.util.StrUtil;
import com.copyctrl.campus.common.constant.HttpConstant;
import com.copyctrl.campus.common.constant.RedisConstant;
import com.copyctrl.campus.common.utils.StringUtils;
import com.example.gateway.config.IgnoreUrlsConfig;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.annotation.Order;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.concurrent.TimeUnit;

/**
 * @author:JH
 * @version:1.0
 *  刷新token存活时间 保证用户可以合法地向后端发送请求 每次请求都要去刷新，不管是否存在都放行。
 */
@Order(0)
@Component
public class TokenFreshFilter implements GlobalFilter {

    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        // 丢掉客户端自带的身份头，只接受本次有效登录态写回的身份
        ServerHttpRequest.Builder builder = request.mutate()
                .headers(headers -> headers.remove(HttpConstant.USER));
        String token = request.getHeaders().getFirst(HttpConstant.AUTHORIZATION);
        if (StrUtil.isNotBlank(token)) {
            String key = RedisConstant.TOKEN_KEY + token;
            String openid = stringRedisTemplate.opsForValue().get(key);
            if (StrUtil.isNotEmpty(openid)) {
                builder.header(HttpConstant.USER, openid);
                stringRedisTemplate.expire(key, RedisConstant.LOGIN_USER_TTL, TimeUnit.MINUTES);
            }
        }
        return chain.filter(exchange.mutate().request(builder.build()).build());
    }
}
