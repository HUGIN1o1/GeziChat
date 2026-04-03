package com.gezicoding.realtimecommunicationservice.exception;


import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.gezicoding.realtimecommunicationservice.common.Result;

import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * 处理未知异常
     * @param err
     * @return
     */
    @ExceptionHandler(value = Exception.class)
    public Result<?> handleUnknownErr(Throwable err) {
        StringBuilder stackTrace = new StringBuilder();
        for (StackTraceElement element : err.getStackTrace()) {
            stackTrace.append(element.toString()).append("\n");
        }
        log.error("Unkown Error Caught In , Stack Trace: {}", stackTrace.toString());
        return Result.ServerError(err.getMessage());
    }

    /**
     * 处理方法参数验证异常
     * @param err
     * @return
     */
    @ExceptionHandler(value = MethodArgumentNotValidException.class)
    public Result<?> handleMethodArgumentNotValidException(MethodArgumentNotValidException err) {
        BindingResult bindingResult = err.getBindingResult();
        Map<String, String> errorMap = new HashMap<>();
        if (bindingResult.hasErrors()) {
            List<FieldError> fieldErrors = bindingResult.getFieldErrors();
            for (FieldError fieldError : fieldErrors) {
                log.error("Field Error: {}", fieldError.getDefaultMessage());
            }
        }
        log.error("Method Argument Not Valid Exception: {}", errorMap);
        return Result.ValidError(errorMap.toString());
    }
}
