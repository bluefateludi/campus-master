package com.copyctrl.campus.portal.dto;

import com.copyctrl.campus.common.domain.User;
import com.copyctrl.model.CampFound;
import lombok.Data;

/**
 * @author:JH
 * @version:1.0
 */
@Data
public class FoundDTO extends CampFound {
    private User user;
    private User gUser;
}
