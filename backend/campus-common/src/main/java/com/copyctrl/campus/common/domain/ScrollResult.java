package com.copyctrl.campus.common.domain;

import lombok.Data;

import java.util.List;

/**
 * @author:JH
 * @version:1.0
 */
@Data
public class ScrollResult<T> {
    private List<T> list;
    private Long minTime;
    private Integer offset;

}
