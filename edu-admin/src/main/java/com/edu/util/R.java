package com.edu.util;

/**
 * 统一响应结果封装类
 * @param <T> 响应数据泛型
 */
public class R<T> {
    
    /**
     * 响应状态码：200表示成功，其他表示失败
     */
    private Integer code;
    
    /**
     * 响应消息
     */
    private String msg;
    
    /**
     * 响应数据
     */
    private T data;

    public Integer getCode() {
        return code;
    }

    public void setCode(Integer code) {
        this.code = code;
    }

    public String getMsg() {
        return msg;
    }

    public void setMsg(String msg) {
        this.msg = msg;
    }

    public T getData() {
        return data;
    }

    public void setData(T data) {
        this.data = data;
    }

    /**
     * 成功响应（带数据）
     * @param data 响应数据
     * @param <T> 数据类型
     * @return R<T> 响应对象
     */
    public static <T> R<T> success(T data) {
        R<T> r = new R<>();
        r.setCode(200);
        r.setMsg("操作成功");
        r.setData(data);
        return r;
    }

    /**
     * 成功响应（无数据）
     * @param <T> 数据类型
     * @return R<T> 响应对象
     */
    public static <T> R<T> success() {
        return success(null);
    }

    /**
     * 失败响应
     * @param code 错误码
     * @param msg 错误消息
     * @param <T> 数据类型
     * @return R<T> 响应对象
     */
    public static <T> R<T> fail(Integer code, String msg) {
        R<T> r = new R<>();
        r.setCode(code);
        r.setMsg(msg);
        return r;
    }
}