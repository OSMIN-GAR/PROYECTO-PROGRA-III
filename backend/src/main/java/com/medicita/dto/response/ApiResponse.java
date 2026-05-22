package com.medicita.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApiResponse<T> {
    private T data;
    private String message;
    @Builder.Default
    private boolean success = true;

    public static <T> ApiResponse<T> ok(T data) {
        return ApiResponse.<T>builder().data(data).success(true).build();
    }

    public static <T> ApiResponse<T> ok(T data, String message) {
        return ApiResponse.<T>builder().data(data).message(message).success(true).build();
    }

    public static <T> ApiResponse<T> error(String message) {
        return ApiResponse.<T>builder().message(message).success(false).build();
    }
}
