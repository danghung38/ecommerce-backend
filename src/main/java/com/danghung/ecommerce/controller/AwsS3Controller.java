package com.danghung.ecommerce.controller;

import com.danghung.ecommerce.dto.response.ApiResponse;
import com.danghung.ecommerce.dto.response.PresignedUploadResponse;
import com.danghung.ecommerce.service.itf.AwsS3Service;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/s3")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "S3 media", description = "Presigned upload URL for product media")
public class AwsS3Controller {
    AwsS3Service awsS3Service;

    @Operation(summary = "Create a presigned upload URL")
    @PostMapping("/upload-url")
    public ApiResponse<PresignedUploadResponse> createUploadUrl(
            @RequestParam String folder,
            @RequestParam String contentType) {
        return ApiResponse.<PresignedUploadResponse>builder()
                .code(HttpStatus.OK.value())
                .message("Upload URL created successfully")
                .result(awsS3Service.generateUploadUrl(folder, contentType))
                .build();
    }
}