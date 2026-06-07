package com.myweb.backend.utils.exception;

import lombok.Data;

/**
 * @Author PangJunjie
 * @Date 2023/11/14/014
 */
@Data
public class RTException extends RuntimeException {
    private Integer code = 500;
    private String msg = "服务器异常";

    public RTException() {
    }

    public RTException(String msg) {
        super(msg);
        this.msg = msg;
    }

    public RTException(Integer code, String msg) {
        super(msg);
        this.code = code;
        this.msg = msg;
    }
}
