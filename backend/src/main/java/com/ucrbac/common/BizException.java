package com.ucrbac.common;

import lombok.Getter;

/**
 * 业务异常。抛出后由全局异常处理器转成 R，message 直接面向用户展示。
 */
@Getter
public class BizException extends RuntimeException {

    private final int code;

    public BizException(String message) {
        this(ResultCode.BAD_REQUEST.getCode(), message);
    }

    public BizException(ResultCode resultCode) {
        this(resultCode.getCode(), resultCode.getMessage());
    }

    public BizException(int code, String message) {
        super(message);
        this.code = code;
    }
}
