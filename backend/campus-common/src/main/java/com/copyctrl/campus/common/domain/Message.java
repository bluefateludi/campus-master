package com.copyctrl.campus.common.domain;

import lombok.Data;

import java.util.Date;

/**
 * @author:JH
 * @version:1.0
 */
@Data
public class Message {
    private Date time;
    private String fromId;
    private String toId;
    private String message;
    /**
     * messageType 1代表上线 2代表下线 3代表在线名单 4代表普通消息
     */
    private String messageType;
}
