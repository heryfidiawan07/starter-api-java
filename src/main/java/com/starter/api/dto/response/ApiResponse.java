package com.starter.api.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Data;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

@Data
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApiResponse<T> {
    private boolean success;
    private String message;
    private T data;
    private PageMeta meta;
    private Object errors;

    public static <T> ResponseEntity<ApiResponse<T>> ok(String message, T data) {
        return ResponseEntity.ok(ApiResponse.<T>builder()
                .success(true).message(message).data(data).build());
    }

    public static <T> ResponseEntity<ApiResponse<T>> okPaged(String message, T data, PageMeta meta) {
        return ResponseEntity.ok(ApiResponse.<T>builder()
                .success(true).message(message).data(data).meta(meta).build());
    }

    public static <T> ResponseEntity<ApiResponse<T>> created(String message, T data) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.<T>builder()
                .success(true).message(message).data(data).build());
    }

    public static <T> ResponseEntity<ApiResponse<T>> badRequest(String message) {
        return ResponseEntity.badRequest().body(ApiResponse.<T>builder()
                .success(false).message(message).build());
    }

    public static <T> ResponseEntity<ApiResponse<T>> badRequest(String message, Object errors) {
        return ResponseEntity.badRequest().body(ApiResponse.<T>builder()
                .success(false).message(message).errors(errors).build());
    }

    public static <T> ResponseEntity<ApiResponse<T>> unauthorized(String message) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(ApiResponse.<T>builder()
                .success(false).message(message).build());
    }

    public static <T> ResponseEntity<ApiResponse<T>> forbidden(String message) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(ApiResponse.<T>builder()
                .success(false).message(message).build());
    }

    public static <T> ResponseEntity<ApiResponse<T>> notFound(String message) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ApiResponse.<T>builder()
                .success(false).message(message).build());
    }

    public static <T> ResponseEntity<ApiResponse<T>> unprocessable(String message, Object errors) {
        return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY).body(ApiResponse.<T>builder()
                .success(false).message(message).errors(errors).build());
    }

    public static <T> ResponseEntity<ApiResponse<T>> serverError(String message) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(ApiResponse.<T>builder()
                .success(false).message(message).build());
    }
}
