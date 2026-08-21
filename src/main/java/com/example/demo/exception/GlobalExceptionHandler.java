package com.example.demo.exception;

import jakarta.persistence.EntityNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

        @ExceptionHandler(EntityNotFoundException.class)
        public ResponseEntity<?> handleNotFound(EntityNotFoundException ex) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of(
                                "timestamp", LocalDateTime.now(),
                                "status", 404,
                                "error", "NOT_FOUND",
                                "message", ex.getMessage()));
        }

        @ExceptionHandler({
                        IllegalArgumentException.class,
                        org.springframework.web.bind.MissingServletRequestParameterException.class,
                        org.springframework.web.multipart.support.MissingServletRequestPartException.class,
                        org.springframework.web.multipart.MultipartException.class,
                        org.springframework.web.bind.MethodArgumentNotValidException.class,
                        jakarta.validation.ConstraintViolationException.class
        })
        public ResponseEntity<?> handleIllegalArgument(Exception ex) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of(
                                "timestamp", LocalDateTime.now(),
                                "status", 400,
                                "error", "BAD_REQUEST",
                                "message", ex.getMessage() == null ? "Validation failed" : ex.getMessage()));
        }

        @ExceptionHandler(Exception.class)
        public ResponseEntity<?> handleGeneric(Exception ex) {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of(
                                "timestamp", LocalDateTime.now(),
                                "status", 500,
                                "error", "INTERNAL_SERVER_ERROR",
                                "message", ex.getMessage() == null ? "Unexpected error" : ex.getMessage()));
        }

        @ExceptionHandler(com.example.demo.exception.AiAnalysisException.class)
        public ResponseEntity<?> handleAiAnalysisException(
                        com.example.demo.exception.AiAnalysisException ex) {
                return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(Map.of(
                                "timestamp", LocalDateTime.now(),
                                "status", 503,
                                "error", "AI_ANALYSIS_FAILURE",
                                "message", ex.getMessage()));
        }

        @ExceptionHandler({ SecurityException.class, org.springframework.security.access.AccessDeniedException.class })
        public ResponseEntity<?> handleSecurityException(Exception ex) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of(
                                "timestamp", LocalDateTime.now(),
                                "status", 403,
                                "error", "FORBIDDEN",
                                "message", ex.getMessage()));
        }
}
