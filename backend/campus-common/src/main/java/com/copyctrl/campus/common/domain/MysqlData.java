package com.copyctrl.campus.common.domain;

import com.copyctrl.campus.common.constant.MapperConstant;
import lombok.Data;

/**
 * @author:JH
 * @version:1.0
 */
@Data
public class MysqlData<T> {
    String Method;
    MapperConstant mapperConstantName;
    T data;
}
