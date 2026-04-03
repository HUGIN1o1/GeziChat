package com.gezicoding.authenservice.exception;

import com.gezicoding.authenservice.common.Result;
import com.gezicoding.authenservice.constant.ErrorEnum;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.mail.EmailException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * @description:
 * @author：戈梓闻 邮箱：hugin1_1@sina.com
 * @date: 2026/1/17
 */
@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    @ExceptionHandler(value = EmailException.class)
    public Result<?> handleEmailException(EmailException err) {
        log.error("验证码发送错误: {}", err.getMessage());
        return Result.UserError(ErrorEnum.CODE_SEND_ERROR.getCode(), ErrorEnum.CODE_SEND_ERROR.getMessage());
    }

    @ExceptionHandler(value = DataBaseException.class)
    public Result<?> handleDataBaseException(DataBaseException err) {
        log.error("数据库错误信息：{}", err.getMessage());

        return Result.ServerError(err.getMessage());
    }

    @ExceptionHandler(value = UserException.class)
    public Result<?> handleUserException(UserException err) {
        log.error("用户错误信息：{}", err.getMessage());

        return Result.UserError(err.getCode(), err.getMessage());
    }

    @ExceptionHandler(value = CodeException.class)
    public Result<?> handleCodeException(CodeException err) {
        log.error("验证码错误：{}", err.getMessage());

        return Result.UserError(err.getCode(), err.getMessage());
    }


    @ExceptionHandler(value = Throwable.class)
    public Result<?> handleTrowable(Throwable err) {
        log.error("未知错误" + err);

        return Result.ServerError(err.getMessage());
    }
}
