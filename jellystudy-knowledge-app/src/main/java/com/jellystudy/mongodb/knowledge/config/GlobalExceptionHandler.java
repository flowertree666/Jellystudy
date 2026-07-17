package com.jellystudy.mongodb.knowledge.config;

import com.jellystudy.mongodb.exception.JellyStudyException;
import org.apache.dubbo.rpc.RpcException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(JellyStudyException.class)
    public ResponseEntity<Map<String, String>> handleJellyStudyException(JellyStudyException exception) {
        HttpStatus status = HttpStatus.resolve(exception.getStatusCode());
        if (status == null) {
            status = HttpStatus.INTERNAL_SERVER_ERROR;
        }
        return ResponseEntity.status(status).body(Map.of("message", exception.getMessage()));
    }

    @ExceptionHandler(RpcException.class)
    public ResponseEntity<Map<String, String>> handleRpcException(RpcException exception) {
        JellyStudyException businessException = findBusinessException(exception);
        if (businessException != null) {
            return handleJellyStudyException(businessException);
        }
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(Map.of("message", "remote dubbo service is unavailable"));
    }

    private JellyStudyException findBusinessException(Throwable throwable) {
        Throwable current = throwable;
        while (current != null) {
            if (current instanceof JellyStudyException businessException) {
                return businessException;
            }
            current = current.getCause();
        }
        return null;
    }
}
