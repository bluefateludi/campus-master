package com.copyctrl.campus.portal.dto;

import com.copyctrl.model.CampGet;
import com.copyctrl.model.CampUser;
import lombok.Data;

/**
 * @author:JH
 * @version:1.0
 */
@Data
public class GetDTO extends CampGet {
    CampUser user;
}
