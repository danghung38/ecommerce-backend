package com.danghung.ecommerce.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;

import java.io.Serializable;
import java.time.Instant;

@JsonInclude(JsonInclude.Include.NON_NULL)
@Builder
public record ApiResponse<T>(
        int code,
        String message,
        T result,
        String path,
        Instant timestamp
) implements Serializable {
    public ApiResponse {
        if (code == 0) {
            code = 200;
        }
    }
}