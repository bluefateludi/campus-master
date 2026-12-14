package com.copyctrl.campus.portal.service;

import com.copyctrl.model.CampUser;

/**
 * @author:JH
 * @version:1.0
 */
public interface UserService {
    /**
     * 新用户注册
     * @param user
     * @return
     */
    int insertUser(CampUser user);

    /**
     * 根据openid获取用户信息,首次获取先存入redis（检验token的时候先从redis中取数据，如果redis中没有，那说明是新用户，直接新增）
     * @param OpenId
     * @return
     */
    CampUser findUserByOpenId(String OpenId);

    /**
     * 修改个人资料
     */

    boolean updateUser(CampUser user);

}
