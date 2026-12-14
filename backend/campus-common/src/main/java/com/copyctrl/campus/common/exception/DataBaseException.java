package com.copyctrl.campus.common.exception;

import com.copyctrl.campus.common.constant.Status;

/**
 * @author:JH
 * @version:1.0
 */
public class DataBaseException extends BaseException{
    public DataBaseException(Status status) {
        super(status);
    }

    public DataBaseException(Integer code, String message) {
        super(code, message);
    }
}
