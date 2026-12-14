package com.copyctrl.admin.dto;

import com.copyctrl.model.CampDynamic;
import com.copyctrl.model.CampUser;
import lombok.Data;

/**
 * @author:JH
 * @version:1.0
 */
@Data
public class DynamicDTO extends CampDynamic {
    CampUser user;
}
