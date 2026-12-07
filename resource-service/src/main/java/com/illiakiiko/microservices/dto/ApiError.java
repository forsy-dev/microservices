package com.illiakiiko.microservices.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import org.springframework.http.HttpStatus;

import java.util.Map;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record ApiError(String errorMessage, Map<String, String> details, String errorCode) {
    public static ApiError of(String message, HttpStatus status) {
        return new ApiError(message, null, String.valueOf(status.value()));
    }
}
