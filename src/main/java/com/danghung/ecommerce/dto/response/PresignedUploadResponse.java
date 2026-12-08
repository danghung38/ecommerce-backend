package com.danghung.ecommerce.dto.response;

import lombok.Builder;

@Builder
public record PresignedUploadResponse(String uploadUrl, String objectKey) {}
