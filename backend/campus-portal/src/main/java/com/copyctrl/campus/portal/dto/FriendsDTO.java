package com.copyctrl.campus.portal.dto;

import com.copyctrl.campus.common.domain.User;
import com.copyctrl.model.CampFriends;
import lombok.Data;

/**
 * @author:JH
 * @version:1.0
 */
@Data
public class FriendsDTO extends CampFriends {
    private User user;
}
