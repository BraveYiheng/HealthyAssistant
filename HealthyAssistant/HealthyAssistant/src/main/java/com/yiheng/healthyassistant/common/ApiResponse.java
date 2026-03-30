package com.yiheng.healthyassistant.common;

import lombok.Data;
import lombok.AllArgsConstructor;

/**
 * 统一 API 响应体
 *
 * @author 梁毅恒
 */
@Data
@AllArgsConstructor
public class ApiResponse<T> {

    /** 响应状态码：200-成功  400-客户端错误  500-服务器错误 */
    private Integer code;

    /** 响应消息 */
    private String message;

    /** 响应数据 */
    private T data;

    /** 时间戳 */
    private Long timestamp;

    public ApiResponse() {
        this.timestamp = System.currentTimeMillis();
    }

    /**
     * 成功响应
     */
    public static <T> ApiResponse<T> success(T data) {
        ApiResponse<T> response = new ApiResponse<>();
        response.code = 200;
        response.message = "success";
        response.data = data;
        response.timestamp = System.currentTimeMillis();
        return response;
    }

    /**
     * 失败响应
     */
    public static <T> ApiResponse<T> fail(Integer code, String message) {
        ApiResponse<T> response = new ApiResponse<>();
        response.code = code;
        response.message = message;
        response.timestamp = System.currentTimeMillis();
        return response;
    }

    /**
     * 服务器错误
     */
    public static <T> ApiResponse<T> error(String message) {
        return fail(500, message);
    }
}

