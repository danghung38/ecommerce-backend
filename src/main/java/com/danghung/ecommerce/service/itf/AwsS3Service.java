package com.danghung.ecommerce.service.itf;

import com.danghung.ecommerce.dto.response.PresignedUploadResponse;
import org.mapstruct.Named;

public interface AwsS3Service {
    PresignedUploadResponse generateUploadUrl(String folder, String contentType);

    @Named("getFileUrl")
    String getFileUrl(String objectKey);
}