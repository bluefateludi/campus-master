package com.copyctrl.consumer.exception;

import lombok.Data;

/**
 * @author:JH
 * @version:1.0
 */
@Data
public class RedisKindException extends RuntimeException {
    private String message;

    public RedisKindException(String message) {
        this.message = message;
    }
}
