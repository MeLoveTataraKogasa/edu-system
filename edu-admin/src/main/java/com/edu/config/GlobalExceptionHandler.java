package com.edu.config;

import com.edu.util.R;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.exc.InvalidFormatException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<R<Map<String, String>>> handleValidationExceptions(MethodArgumentNotValidException ex) {
        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getAllErrors().forEach(error -> {
            String fieldName = ((FieldError) error).getField();
            String errorMessage = error.getDefaultMessage();
            errors.put(fieldName, errorMessage);
        });
        R<Map<String, String>> response = new R<>();
        response.setCode(400);
        response.setMsg("参数校验失败");
        response.setData(errors);
        return ResponseEntity.badRequest().body(response);
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<R<String>> handleTypeMismatchException(MethodArgumentTypeMismatchException ex) {
        R<String> response = new R<>();
        response.setCode(400);
        response.setMsg("参数类型错误: " + ex.getName() + " 应为 " + 
            (ex.getRequiredType() != null ? ex.getRequiredType().getSimpleName() : "未知类型"));
        return ResponseEntity.badRequest().body(response);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<R<String>> handleIllegalArgumentException(IllegalArgumentException ex) {
        R<String> response = new R<>();
        response.setCode(400);
        response.setMsg(ex.getMessage());
        return ResponseEntity.badRequest().body(response);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<R<String>> handleHttpMessageNotReadable(HttpMessageNotReadableException ex) {
        R<String> response = new R<>();
        response.setCode(400);
        
        Throwable cause = ex.getCause();
        if (cause instanceof InvalidFormatException) {
            InvalidFormatException ife = (InvalidFormatException) cause;
            response.setMsg("参数格式错误: " + ife.getValue() + " 不是有效的 " + ife.getTargetType().getSimpleName());
        } else if (cause instanceof JsonMappingException) {
            response.setMsg("请求体解析错误: " + cause.getMessage());
        } else {
            response.setMsg("请求体格式错误");
        }
        
        return ResponseEntity.badRequest().body(response);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<R<String>> handleException(Exception ex) {
        ex.printStackTrace();
        R<String> response = new R<>();
        response.setCode(500);
        response.setMsg("服务器内部错误: " + ex.getMessage());
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
    }
}