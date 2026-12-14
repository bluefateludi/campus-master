package com.copyctrl.campus.portal.service;

import com.copyctrl.campus.common.domain.ScrollResult;
import com.copyctrl.campus.common.domain.User;
import com.copyctrl.campus.portal.dto.DynamicDTO;
import com.copyctrl.campus.portal.dto.PassageDTO;
import com.copyctrl.model.CampDynamic;

import java.util.List;

/**
 * @author:JH
 * @version:1.0
 */
public interface DynamicService {
    /**
     * 发布动态
     * @param dynamic
     * @return
     */
    int addDynamic(CampDynamic dynamic);

    /**
     * 修改动态
     * @param dynamic
     * @return
     */
    int updateDynamic(CampDynamic dynamic);

    /**
     * 删除动态
     * @param id
     * @return
     */
    int deleteDynamic(Integer id);

    /**
     * 查找自己/好友的全部动态
     * @param userId
     * @return
     */
    ScrollResult<DynamicDTO> getDynamics(Integer userId, Integer offset, Long max,Integer userId2);

    /**
     * 查询所有关注的朋友动态
     * @param userId
     * @param offset
     * @param max
     * @return
     */
    ScrollResult<DynamicDTO> getAllDynamics(Integer userId, Integer offset, Long max);

    /**
     * 点赞
     * @param userId
     * @param dynamicId
     * @return
     */
    Long liked(String userId, String dynamicId);

    /**
     * 取消点赞
     * @param userId
     * @param dynamicId
     * @return
     */
    Long cancel(String userId, String dynamicId);

    /**
     * 修改动态评论数,由于是异步调用的，暂不考虑做消息队列的异步
     */
    int updateCommentsNumber(Integer dId,Integer commentsNumber);
}
