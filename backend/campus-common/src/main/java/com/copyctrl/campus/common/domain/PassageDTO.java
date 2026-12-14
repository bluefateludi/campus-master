package com.copyctrl.campus.common.domain;

import lombok.Data;

import java.util.Date;

/**
 * @author:JH
 * @version:1.0
 * 首页展示用，不需要查询到内容
 */
@Data
public class PassageDTO {
    private Integer id;
    private String title;
    private Integer kind;
    private Integer hot;
    private String pic;
    private String summary;
    private Date createTime;
}
