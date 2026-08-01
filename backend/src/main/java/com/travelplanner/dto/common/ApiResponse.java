package com.travelplanner.dto.common;

import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * Standard envelope for API responses.
 *
 * @param <T> the type of the response payload
 */
public class ApiResponse<T> {

    private final boolean success;
    private final String message;
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private final String providerMessage;
    private final T data;

    public ApiResponse(boolean success, String message, T data) {
        this(success, message, null, data);
    }

    public ApiResponse(boolean success, String message, String providerMessage, T data) {
        this.success = success;
        this.message = message;
        this.providerMessage = providerMessage;
        this.data = data;
    }

    public static <T> ApiResponse<T> success(String message, T data) {
        return new ApiResponse<>(true, message, data);
    }

    public static <T> ApiResponse<T> success(String message, String providerMessage, T data) {
        return new ApiResponse<>(true, message, providerMessage, data);
    }

    public static <T> ApiResponse<T> failure(String message, T data) {
        return new ApiResponse<>(false, message, data);
    }

    public boolean isSuccess() {
        return success;
    }

    public String getMessage() {
        return message;
    }

    public String getProviderMessage() {
        return providerMessage;
    }

    public T getData() {
        return data;
    }
}
