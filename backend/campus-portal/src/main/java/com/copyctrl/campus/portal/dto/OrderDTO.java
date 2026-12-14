package com.copyctrl.campus.portal.dto;

import com.copyctrl.model.CampAddress;
import com.copyctrl.model.CampGoods;
import com.copyctrl.model.CampOrder;
import com.copyctrl.model.CampUser;
import lombok.Data;

/**
 * @author:JH
 * @version:1.0
 */
@Data
public class OrderDTO extends CampOrder {
    CampAddress address;
    CampGoods goods;
}
