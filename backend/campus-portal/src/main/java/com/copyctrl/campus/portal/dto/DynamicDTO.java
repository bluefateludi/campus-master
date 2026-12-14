package com.copyctrl.campus.portal.dto;

import com.copyctrl.campus.common.domain.User;
import com.copyctrl.model.CampDynamic;
import lombok.Data;

import java.util.Date;

/**
 * @author:JH
 * @version:1.0
 */
@Data
public class DynamicDTO {
    private Integer id;

    private Integer userId;

    private User user;

    private String[] pic;

    private Integer likes;

    private Date createTime;

    private Date updateTime;

    private String body;

    private Integer liked;

    private Integer comments;
}
