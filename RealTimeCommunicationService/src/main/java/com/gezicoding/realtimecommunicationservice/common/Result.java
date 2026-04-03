package com.gezicoding.realtimecommunicationservice.common;


import lombok.Data;
import lombok.experimental.Accessors;

import com.gezicoding.realtimecommunicationservice.constant.ErrorEnum;

import org.springframework.http.HttpStatus;

/**
 * @description: Result
 * @author：戈梓闻 邮箱：hugin1_1@sina.com
 * @date: 2026/1/17
 */
@Data
@Accessors(chain = true)
public class Result <T>{
    private int code;
    private String msg;
    private T data;


    /**
     * 完成请求
     * @param data
     * @return
     * @param <T>
     */
    public static <T> Result<T> Ok(T data) {
        Result<T> r = new Result<T>();
        return r.setCode(HttpStatus.OK.value())
                .setData(data)
                .setMsg(ErrorEnum.SUCCESS.getMessage());
    }

    /**
     * 错误结果
     * @param meg
     * @return
     * @param <T>
     */
    public static <T> Result<T> DataBaseError(String meg) {
        Result<T> r = new Result<T>();
        return r.setCode(HttpStatus.INTERNAL_SERVER_ERROR.value()).setMsg(meg);
    }

    /**
     * 服务器错误
     * @param msg
     * @return
     * @param <T>
     */
    public static <T> Result<T> ServerError(String msg) {
        Result<T> r = new Result<>();
        return r.setCode(HttpStatus.INTERNAL_SERVER_ERROR.value()).setMsg(msg);
    }

    /**
     * 
     * @param <T>
     * @param msg
     * @return
     */
    public static <T> Result<T> ValidError(String msg) {
        Result<T> r = new Result<>();
        return r.setCode(HttpStatus.BAD_REQUEST.value()).setMsg(msg);
    }

    /**
     * 用户错误，和用户有关的错误
     * @param code
     * @param msg
     * @return
     * @param <T>
     */
    public static <T> Result<T> UserError(int code, String msg) {
        Result<T> r = new Result<>();
        return r.setCode(code).setMsg(msg);
    }
}
