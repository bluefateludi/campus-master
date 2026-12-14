package com.copyctrl.campus.portal.service;

import com.copyctrl.campus.portal.dto.OrderDTO;
import com.copyctrl.model.CampOrder;

import java.util.List;
import java.util.Map;

/**
 * @author:JH
 * @version:1.0
 */
public interface OrderService {
    int addOrder(CampOrder order);
    int deleteOrder(Integer order);
    Map<String,List<OrderDTO>>  findByUid(Integer uid);
    int updateOrder(CampOrder order);
}
