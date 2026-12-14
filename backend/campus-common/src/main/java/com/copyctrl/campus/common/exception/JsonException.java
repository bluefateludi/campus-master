package com.copyctrl.campus.common.exception;

import com.copyctrl.campus.common.constant.Status;
import lombok.Getter;

/**
 * <p>
 * JSON异常
 * </p>
 */
@Getter
public class JsonException extends BaseException {

    public JsonException(Status status) {
        super(status);
    }

    public JsonException(Integer code, String message) {
        super(code, message);
    }
}
