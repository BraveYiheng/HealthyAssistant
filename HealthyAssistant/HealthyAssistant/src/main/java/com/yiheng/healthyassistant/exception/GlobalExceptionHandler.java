package com.yiheng.healthyassistant.exception;

import com.yiheng.healthyassistant.common.ApiResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * 全局异常处理器
 * 业务异常按 code 返回对应 HTTP 状态，便于前端统一在 catch 中读取 message
 *
 * @author 梁毅恒
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * 业务异常处理：返回与 code 对应的 HTTP 状态，body 为统一 ApiResponse
     */
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ApiResponse<Object>> handleBusinessException(BusinessException e) {
        log.error("业务异常发生: {}", e.getMessage());
        ApiResponse<Object> body = ApiResponse.fail(e.getCode(), e.getMessage());
        HttpStatus status = statusFromCode(e.getCode());
        return ResponseEntity.status(status).body(body);
    }

    private static HttpStatus statusFromCode(int code) {
        return switch (code) {
            case 401 -> HttpStatus.UNAUTHORIZED;
            case 403 -> HttpStatus.FORBIDDEN;
            case 404 -> HttpStatus.NOT_FOUND;
            case 500 -> HttpStatus.INTERNAL_SERVER_ERROR;
            default -> HttpStatus.BAD_REQUEST; // 400 及其他
        };
    }

    /**
     * 其他异常处理
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Object>> handleException(Exception e) {
        log.error("系统异常发生: ", e);
        ApiResponse<Object> body = ApiResponse.error("系统出现错误，请稍后再试");
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(body);
    }
}

