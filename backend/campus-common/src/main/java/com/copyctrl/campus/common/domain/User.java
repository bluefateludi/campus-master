package com.copyctrl.campus.common.domain;

import lombok.Data;

/**
 * @author:JH
 * @version:1.0
 */
@Data
public class User {
    private Integer id;

    private String name;

    private Integer level;

    private Integer score;

    private Integer universityId;

    private String icon;

}

