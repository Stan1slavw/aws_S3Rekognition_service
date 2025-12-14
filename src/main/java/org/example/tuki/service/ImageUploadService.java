package org.example.tuki.service;

import java.time.Duration;
import java.util.UUID;

import org.example.tuki.config.AwsProperties;
import org.example.tuki.dto.PresignedUploadResponse;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.PresignedPutObjectRequest;
import software.amazon.awssdk.services.s3.presigner.model.PutObjectPresignRequest;
import software.amazon.awssdk.services.s3.presigner.model.GetObjectPresignRequest;
import software.amazon.awssdk.services.s3.presigner.model.PresignedGetObjectRequest;

@Service
public class ImageUploadService {

    private final S3Presigner presigner;
    private final AwsProperties properties;

    public ImageUploadService(S3Presigner presigner, AwsProperties properties) {
        this.presigner = presigner;
        this.properties = properties;
    }

    public PresignedUploadResponse createUploadUrl(String contentType) {
        String imageId = UUID.randomUUID().toString();
        String s3Key = "uploads/%s".formatted(imageId);

        String resolvedContentType = StringUtils.hasText(contentType) ? contentType : "image/jpeg";
        PutObjectRequest putObjectRequest = PutObjectRequest.builder()
                .bucket(properties.getBucket())
                .key(s3Key)
                .contentType(resolvedContentType)
                .build();

        Duration ttl = properties.getUploadUrlTtl();
        PutObjectPresignRequest presignRequest = PutObjectPresignRequest.builder()
                .putObjectRequest(putObjectRequest)
                .signatureDuration(ttl)
                .build();

        PresignedPutObjectRequest presigned = presigner.presignPutObject(presignRequest);

        return new PresignedUploadResponse(
                imageId,
                s3Key,
                presigned.url().toString(),
                ttl.getSeconds()
        );
    }

    public String createViewUrl(String s3Key) {
        Duration ttl = properties.getUploadUrlTtl();
        GetObjectRequest getObjectRequest = GetObjectRequest.builder()
                .bucket(properties.getBucket())
                .key(s3Key)
                .build();

        GetObjectPresignRequest presignRequest = GetObjectPresignRequest.builder()
                .getObjectRequest(getObjectRequest)
                .signatureDuration(ttl)
                .build();

        PresignedGetObjectRequest presigned = presigner.presignGetObject(presignRequest);
        return presigned.url().toString();
    }
}
