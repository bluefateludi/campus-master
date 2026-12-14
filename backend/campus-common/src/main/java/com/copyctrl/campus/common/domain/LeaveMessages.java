package com.copyctrl.campus.common.domain;

import lombok.Data;

import java.util.List;
import java.util.Set;

/**
 * @author:JH
 * @version:1.0
 */
@Data
public class LeaveMessages {
    int size;
    Set<String> messages;
    //默认5 方便前端展示用
    private String messageType;
}
