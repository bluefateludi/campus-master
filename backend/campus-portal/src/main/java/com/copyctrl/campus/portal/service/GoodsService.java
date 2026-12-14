package com.copyctrl.campus.portal.service;

import com.copyctrl.model.CampGoods;

import java.util.List;
import java.util.Map;

/**
 * @author:JH
 * @version:1.0
 */
public interface GoodsService {
    /**
     * 新增二手商品
     */
    int add(CampGoods goods);
    /**
     * 修改
     */
    int update(CampGoods goods);
    /**
     *删除
     */
    int delete(CampGoods goods);
    /**
     * 查询所有商品
     */
    Map<String,List<CampGoods>> findAll(Integer id);
    /**
     * 根据用户id查询商品
     */
    List<CampGoods> findByUser(Integer id);
}
