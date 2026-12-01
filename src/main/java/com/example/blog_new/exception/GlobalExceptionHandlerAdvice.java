package com.example.blog_new.exception;

import com.example.blog_new.vo.ResponseMessage;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.logging.Logger;

@RestControllerAdvice
public class GlobalExceptionHandlerAdvice {

    Logger logger = Logger.getLogger(GlobalExceptionHandlerAdvice.class.getName());

    @ExceptionHandler(Exception.class)
    public ResponseMessage<String> handleException(Exception e){
        logger.warning(e.getMessage());
        return new ResponseMessage<>(500, "服务器内部错误", e.getMessage());
    }
}
