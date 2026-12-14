package com.copyctrl.campus.common.domain;

import lombok.Data;
/**
 * @author:JH
 * @version:1.0
 */
@Data
public class SendData {
    MysqlData mysqlData;
    RedisData redisData;
    /**
     * true 为redis
     * false 为mysql
     */
    boolean DataType;
}
