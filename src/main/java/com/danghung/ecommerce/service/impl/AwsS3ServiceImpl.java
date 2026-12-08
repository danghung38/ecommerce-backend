package com.danghung.ecommerce.service.impl;

import com.danghung.ecommerce.dto.response.PresignedUploadResponse;
import com.danghung.ecommerce.exception.AppException;
import com.danghung.ecommerce.exception.ErrorCode;
import com.danghung.ecommerce.service.itf.AwsS3Service;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.services.s3.S3Utilities;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;

import java.time.Duration;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class AwsS3ServiceImpl implements AwsS3Service {
    static final Map<String, String> FILE_EXTENSIONS = Map.of(
            "image/jpeg", "jpg", "image/png", "png", "image/webp", "webp", "image/gif", "gif",
            "video/mp4", "mp4", "video/webm", "webm", "video/quicktime", "mov");

    S3Presigner s3Presigner;
    S3Utilities s3Utilities;

    @NonFinal
    @Value("${aws.s3.bucket-name}")
    String bucketName;

    @Override
    @PreAuthorize("hasRole('ADMIN')")
    public PresignedUploadResponse generateUploadUrl(String productVariantId, String contentType) {
        try {
            productVariantId = UUID.fromString(productVariantId).toString();
        } catch (IllegalArgumentException | NullPointerException ex) {
            throw new AppException(ErrorCode.INVALID_REQUEST);
        }
        String extension = contentType == null ? null : FILE_EXTENSIONS.get(contentType);
        if (extension == null) {
            throw new AppException(ErrorCode.UNSUPPORTED_MEDIA_TYPE);
        }
        String folder = contentType.startsWith("image/") ? "images" : "videos";
        String objectKey = "products/variants/" + productVariantId + "/" + folder + "/"
                + UUID.randomUUID() + "_" + productVariantId + "." + extension;
        String uploadUrl = s3Presigner.presignPutObject(request -> request
                .signatureDuration(Duration.ofMinutes(15))
                .putObjectRequest(r -> r.bucket(bucketName).key(objectKey)
                        .contentType(contentType).ifNoneMatch("*")))
                .url().toString();
        return PresignedUploadResponse.builder()
                .uploadUrl(uploadUrl)
                .objectKey(objectKey)
                .build();
    }

    @Override
    public String getFileUrl(String objectKey) {
        if (objectKey == null || objectKey.isBlank()) {
            return null;
        }
        return s3Utilities.getUrl(r -> r.bucket(bucketName).key(objectKey)).toExternalForm();
    }

}
