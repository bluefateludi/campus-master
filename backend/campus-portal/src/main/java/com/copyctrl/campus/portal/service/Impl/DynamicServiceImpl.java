package com.copyctrl.campus.portal.service.Impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.copyctrl.campus.common.constant.RedisConstant;
import com.copyctrl.campus.common.domain.*;
import com.copyctrl.campus.portal.dto.DynamicDTO;
import com.copyctrl.campus.portal.service.CommentService;
import com.copyctrl.campus.portal.service.DynamicService;
import com.copyctrl.campus.portal.util.RedisUtil;
import com.copyctrl.mapper.CampDynamicMapper;
import com.copyctrl.model.CampDynamic;
import com.copyctrl.model.CampDynamicExample;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

/**
 * @author:JH
 * @version:1.0 TODO 待完善,feed流拉模式，动态推送
 */
@Service
@Slf4j
public class DynamicServiceImpl implements DynamicService {
    @Autowired
    CampDynamicMapper mapper;

    @Autowired
    StringRedisTemplate redisTemplate;

    @Autowired
    CommentService commentService;

    private DynamicDTO toDTO(CampDynamic dynamic) {
        DynamicDTO dto = new DynamicDTO();
        BeanUtil.copyProperties(dynamic, dto, "pic");
        // 兼容旧版点赞写入的 [file.png,] 和无配图的 []。
        String names = StrUtil.removeAll(StrUtil.nullToEmpty(dynamic.getPic()), '[', ']', '"');
        dto.setPic(Arrays.stream(names.split(",")).map(String::trim)
                .filter(StrUtil::isNotBlank).toArray(String[]::new));
        return dto;
    }

    private void cache(DynamicDTO dto) {
        redisTemplate.opsForValue().set(RedisConstant.DYNAMIC_KEY + dto.getId(), JSONUtil.toJsonStr(dto));
    }

    private DynamicDTO loadPost(String id) {
        String json = redisTemplate.opsForValue().get(RedisConstant.DYNAMIC_KEY + id);
        if (StrUtil.isNotBlank(json)) {
            DynamicDTO dto = JSONUtil.toBean(json, DynamicDTO.class);
            if (dto.getUserId() != null) {
                if (dto.getPic() == null || (dto.getPic().length == 1 && StrUtil.isBlank(dto.getPic()[0]))) {
                    dto.setPic(new String[0]);
                }
                return dto;
            }
        }
        // 索引可能先于旧版异步缓存到达，仅在数据库也没有这条动态时清理索引。
        CampDynamic row = mapper.selectByPrimaryKey(Integer.valueOf(id));
        if (row == null) return null;
        DynamicDTO dto = toDTO(row);
        cache(dto);
        return dto;
    }

    @Override
    public int addDynamic(CampDynamic dynamic) {
        dynamic.setCreateTime(new Date());
        dynamic.setLikes(0);
        dynamic.setComments(0);
        int insert = mapper.insert(dynamic);
        if (insert == 1) {
            // 正文先写入，再发布索引，保证发布后立即返回列表也能读到。
            cache(toDTO(dynamic));
            executePublish(dynamic.getUserId(), dynamic);
        }
        return insert;
    }

    /**
     * @param dynamic
     * @return
     */
    @Override
    public int updateDynamic(CampDynamic dynamic) {
        CampDynamicExample example = new CampDynamicExample();
        example.createCriteria().andIdEqualTo(dynamic.getId());
        int i = mapper.updateByExampleSelective(dynamic, example);
        if (i == 1) {
            cache(toDTO(mapper.selectByPrimaryKey(dynamic.getId())));
        }
        return i;
    }

    /**
     * 删除动态，异步删除mysql中的数据，异步删除redis中的评论，异步删除MySQL中的评论。
     * TODO 对于异步线程是否可以开启事务，如果异步方法出现异常，调用异步方法的方法是否可以回滚？
     *
     * @param id
     * @return
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int deleteDynamic(Integer id) {
        int i = mapper.deleteByPrimaryKey(id);
        if (i == 1) {
            //做异步
            execute(id);
        }
        return i;
    }

    @Override
    public ScrollResult<DynamicDTO> getDynamics(Integer userId, Integer offset, Long max, Integer viewer) {
        return page(RedisConstant.DYNAMIC_USER_WRITE + userId, offset, max, viewer);
    }

    @Override
    public ScrollResult<DynamicDTO> getAllDynamics(Integer userId, Integer offset, Long max) {
        return page(RedisConstant.DYNAMIC_USER_SAVE + userId, offset, max, userId);
    }

    private ScrollResult<DynamicDTO> page(String key, int offset, long max, Integer viewer) {
        ScrollResult<String> ids = RedisUtil.getDynamicByPage(redisTemplate, key, max, offset, 10);
        ScrollResult<DynamicDTO> result = new ScrollResult<>();
        result.setOffset(ids.getOffset());
        result.setMinTime(ids.getMinTime());
        List<DynamicDTO> list = new ArrayList<>();
        result.setList(list);
        if (ids.getList() == null) return result;
        Set<String> likes = redisTemplate.opsForSet().members(RedisConstant.USER_LIKED_IDS + viewer);
        for (String id : ids.getList()) {
            DynamicDTO dto = loadPost(id);
            if (dto == null) {
                redisTemplate.opsForZSet().remove(key, id);
                continue;
            }
            dto.setUser(getUserById(dto.getUserId().toString()));
            dto.setLiked(likes != null && likes.contains(id) ? 1 : 0);
            list.add(dto);
        }
        return result;
    }

    @Override
    public Long liked(String userId, String dynamicId) {
        Long add = redisTemplate.opsForSet().add(RedisConstant.USER_LIKED_IDS + userId, dynamicId);
        if (add != null && add == 1) {
            DynamicDTO dto = loadPost(dynamicId);
            CampDynamic dynamic = new CampDynamic();
            dynamic.setId(dto.getId());
            dynamic.setLikes(dto.getLikes() + 1);
            updateDynamic(dynamic);
        }
        return add;
    }

    @Override
    public Long cancel(String userId, String dynamicId) {
        Long remove = redisTemplate.opsForSet().remove(RedisConstant.USER_LIKED_IDS + userId, dynamicId);
        if (remove != null && remove == 1) {
            DynamicDTO dto = loadPost(dynamicId);
            CampDynamic dynamic = new CampDynamic();
            dynamic.setId(dto.getId());
            dynamic.setLikes(dto.getLikes() - 1);
            updateDynamic(dynamic);
        }
        return remove;
    }

    @Override
    public int updateCommentsNumber(Integer dId,Integer num) {
        CampDynamicExample example = new CampDynamicExample();
        example.createCriteria().andIdEqualTo(dId);
        CampDynamic dynamic=new CampDynamic();
        dynamic.setComments(num);
        dynamic.setId(dId);
        int i = mapper.updateByExampleSelective(dynamic, example);
        if (i == 1) {
            String json = redisTemplate.opsForValue().get(RedisConstant.DYNAMIC_KEY + dId);
            DynamicDTO dynamicDTO = JSONUtil.toBean(json, DynamicDTO.class);
            dynamicDTO.setComments(num);
            redisTemplate.opsForValue().set(RedisConstant.DYNAMIC_KEY + dId,JSONUtil.toJsonStr(dynamicDTO));
        }
        return i;
    }


    /**
     * 异步删除评论
     *
     * @param id 处理动态的id，拼接redis的key值,删除redis收件箱中的id，这个不好删除，应该在用户取动态时，获取到null时随手删除
     */
    @Async("defaultThreadPoolExecutor")
    public void execute(Integer id) {
        redisTemplate.delete(RedisConstant.DYNAMIC_KEY + id);
        commentService.deleteByTextId(id, 1);
    }

    /**
     * 把动态id推送到关注者的收件箱
     *
     * @param dynamic
     * @PARAM userId
     */
    @Async("defaultThreadPoolExecutor")
    public void executePublish(Integer userId, CampDynamic dynamic) {
        //取出所有粉丝id，循环把动态id插入收件箱
        Set<String> members = redisTemplate.opsForSet().members(RedisConstant.USER_IS_FOLLOWED + userId);
        Set<String> recipients = new HashSet<>(members);
        recipients.add(userId.toString());
        for (String member : recipients) {
            String key = RedisConstant.DYNAMIC_USER_SAVE + member;
            redisTemplate.opsForZSet().add(key, dynamic.getId().toString(), dynamic.getCreateTime().getTime());
        }
        //把文章id存入redis中用户自己动态的kv中
        redisTemplate.opsForZSet().add(RedisConstant.DYNAMIC_USER_WRITE + userId, dynamic.getId().toString(), dynamic.getCreateTime().getTime());

    }

    public User getUserById(String userId) {
        Object openid = redisTemplate.opsForHash().get(RedisConstant.ID_OPENID, userId.toString());
        String json = redisTemplate.opsForValue().get(RedisConstant.USER_KEY + openid);
        User user = JSONUtil.toBean(json, User.class);
        return user;
    }

}
