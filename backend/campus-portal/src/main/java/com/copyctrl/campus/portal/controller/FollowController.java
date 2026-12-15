package com.copyctrl.campus.portal.controller;

import cn.hutool.json.JSONUtil;
import com.copyctrl.campus.common.constant.HttpConstant;
import com.copyctrl.campus.common.constant.RedisConstant;
import com.copyctrl.campus.common.constant.Status;
import com.copyctrl.campus.common.domain.User;
import com.copyctrl.campus.common.exception.DataBaseException;
import com.copyctrl.campus.common.model.ApiResponse;
import com.copyctrl.campus.portal.service.FollowService;
import com.copyctrl.model.CampFollow;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * @author:JH
 * @version:1.0
 */
@RestController
@RequestMapping("/follow")
public class FollowController {
    @Autowired
    FollowService followService;

    @Autowired
    StringRedisTemplate redisTemplate;
    @PostMapping("/{follow}")
    public ApiResponse guanzhu(@PathVariable String follow, HttpServletRequest request){
        CampFollow bean = JSONUtil.toBean(follow, CampFollow.class);
        bean.setUserId(currentUser(request).getId());
        if (bean.getFollow() == null || bean.getUserId().equals(bean.getFollow())) {
            return ApiResponse.ofFailure("请选择其他同学");
        }
        int follow1 = followService.follow(bean);
        if (follow1==0){
            throw new DataBaseException(Status.UNKNOWN_ERROR);
        }
        return ApiResponse.ofSuccess(null);
    }

    @DeleteMapping("/{follow}")
    public ApiResponse quguan(@PathVariable String follow, HttpServletRequest request){
        CampFollow bean = JSONUtil.toBean(follow, CampFollow.class);
        bean.setUserId(currentUser(request).getId());
        if (bean.getFollow() == null || bean.getUserId().equals(bean.getFollow())) {
            return ApiResponse.ofFailure("请选择其他同学");
        }
        int follow1 = followService.delete(bean);
        if (follow1==0){
            throw new DataBaseException(Status.UNKNOWN_ERROR);
        }
        return ApiResponse.ofSuccess(null);
    }
    @GetMapping
    public ApiResponse getCount(HttpServletRequest request){
        User user = currentUser(request);
        //粉丝数量
        Long size = countOthers(RedisConstant.USER_IS_FOLLOWED, String.valueOf(user.getId()));
        //关注数量
        Long size1 = countOthers(RedisConstant.USER_FOLLOW, String.valueOf(user.getId()));
        //好友数量
        Long size2 = countOthers(RedisConstant.USER_FRIEND, String.valueOf(user.getId()));
        Map result=new HashMap();
        result.put("follow",size);
        result.put("attention",size1);
        result.put("friend",size2);
        return ApiResponse.ofSuccess(result);
    }

    @GetMapping("/followers")
    public ApiResponse getAllFollowers(HttpServletRequest request){
        User user = currentUser(request);
        List<User> allFollowers = followService.findAllFollowers(user.getId());
        return ApiResponse.ofSuccess(allFollowers);
    }

    @GetMapping("/attention")
    public ApiResponse getAllAttentions(HttpServletRequest request){
        User user = currentUser(request);
        List<User> allFollowers = followService.findAllAttentions(user.getId());
        return ApiResponse.ofSuccess(allFollowers);
    }

    @GetMapping("/{id}")
    public ApiResponse getCountById(@PathVariable String id,HttpServletRequest request){
        User user = currentUser(request);
        //粉丝数量
        Long size = countOthers(RedisConstant.USER_IS_FOLLOWED, String.valueOf(id));
        //关注数量
        Long size1 = countOthers(RedisConstant.USER_FOLLOW, String.valueOf(id));
        Set<String> union = redisTemplate.opsForSet().intersect(RedisConstant.USER_FRIEND + id, RedisConstant.USER_FRIEND + user.getId());
        union.remove(id);
        union.remove(user.getId().toString());
        Map result=new HashMap();
        result.put("follow",size);
        result.put("attention",size1);
        result.put("friend",union);
        return ApiResponse.ofSuccess(result);
    }

    //看是否关注
    @GetMapping("/ed/{id}")
    public ApiResponse isFollowedOrNot(@PathVariable String id,HttpServletRequest request){
        User user = currentUser(request);
        Set<String> members = redisTemplate.opsForSet().members(RedisConstant.USER_FOLLOW + user.getId());
        boolean contains = members.contains(id);
        return ApiResponse.ofSuccess(contains);
    }

    @GetMapping("/friends")
    public ApiResponse getAllFriends(HttpServletRequest request){
        return ApiResponse.ofSuccess(followService.findAllFriends(currentUser(request).getId()));
    }

    private User currentUser(HttpServletRequest request) {
        String key = RedisConstant.USER_KEY + request.getHeader(HttpConstant.USER);
        return JSONUtil.toBean(redisTemplate.opsForValue().get(key), User.class);
    }

    // 旧版本把自己也加进了三个集合。
    private long countOthers(String prefix, String id) {
        String key = prefix + id;
        Long size = redisTemplate.opsForSet().size(key);
        return size == null ? 0 : size - (Boolean.TRUE.equals(redisTemplate.opsForSet().isMember(key, id)) ? 1 : 0);
    }
}
