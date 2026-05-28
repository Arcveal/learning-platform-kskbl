package com.learning.common;

/**
 * 统一 API 返回结果封装
 *
 * @param <T> 数据类型
 */
public class Result<T> {

    /** 状态码：200成功，其他为错误 */
    private int code;

    /** 提示信息 */
    private String message;

    /** 返回数据 */
    private T data;

    private Result() {}

    // ==================== 静态工厂方法 ====================

    /** 成功（无数据） */
    public static <T> Result<T> success() {
        Result<T> r = new Result<>();
        r.code = 200;
        r.message = "操作成功";
        return r;
    }

    /** 成功（带数据） */
    public static <T> Result<T> success(T data) {
        Result<T> r = new Result<>();
        r.code = 200;
        r.message = "操作成功";
        r.data = data;
        return r;
    }

    /** 成功（自定义消息+数据） */
    public static <T> Result<T> success(String message, T data) {
        Result<T> r = new Result<>();
        r.code = 200;
        r.message = message;
        r.data = data;
        return r;
    }

    /** 失败 */
    public static <T> Result<T> error(int code, String message) {
        Result<T> r = new Result<>();
        r.code = code;
        r.message = message;
        return r;
    }

    /** 失败（默认400） */
    public static <T> Result<T> error(String message) {
        return error(400, message);
    }

    // ==================== Getter/Setter ====================

    public int getCode() { return code; }
    public void setCode(int code) { this.code = code; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public T getData() { return data; }
    public void setData(T data) { this.data = data; }
}
