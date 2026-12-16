package com.intelliknow.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    // Sends our own error message and status code to the frontend
    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<Map<String, String>> handleError(ResponseStatusException error) {
        log.warn("Request failed: {}", error.getReason());
        return ResponseEntity.status(error.getStatusCode())
                .body(Map.of("message", String.valueOf(error.getReason())));
    }

    // Runs when the PDF is bigger than the limit in application.properties
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<Map<String, String>> handleBigFile(MaxUploadSizeExceededException error) {
        return ResponseEntity.status(413)
                .body(Map.of("message", "File is too big. Maximum size is 20 MB."));
    }
}
