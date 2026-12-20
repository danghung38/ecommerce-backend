package com.danghung.ecommerce.dto.request;

import jakarta.validation.constraints.*;

public record ReviewRequest(@NotNull(message = "INVALID_NULL")
                            @Min(value = 1, message = "MIN_INVALID")
                            @Max(value = 5, message = "MAX_INVALID") Byte rating,
                            @Size(max = 2000, message = "CONTENT_TOO_LONG") String comment) {
    public ReviewRequest { comment = comment == null ? "" : comment.trim(); }
}
