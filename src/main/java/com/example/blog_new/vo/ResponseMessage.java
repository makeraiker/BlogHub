package com.example.blog_new.vo;

public class ResponseMessage<T> {
    private int statusCode;
    private String message;
    private T data;

    public ResponseMessage(int statusCode, String message, T data) {
        this.statusCode = statusCode;
        this.message = message;
        this.data = data;
    }

    public static ResponseMessage<Void> success() {
        return new ResponseMessage<>(200,"success",null);
    }

    public static <T> ResponseMessage<T> success(T data) {
        return new ResponseMessage<>(200,"success",data);
    }

    public static <T> ResponseMessage<T> fail(int statusCode, String message,T data) {
        return new ResponseMessage<>(statusCode,message,data);
    }

    public void setStatusCode(int statusCode) {
        this.statusCode = statusCode;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public void setData(T data) {
        this.data = data;
    }

    public int getStatusCode() {
        return statusCode;
    }

    public String getMessage() {
        return message;
    }

    public T getData() {
        return data;
    }
}
