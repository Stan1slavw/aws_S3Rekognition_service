package org.example.tuki.dto;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class PresignedUploadResponse {

    private String imageId;
    private String s3Key;
    private String uploadUrl;
    private long expiresInSeconds;
    public PresignedUploadResponse(String imageId, String s3Key, String uploadUrl, long expiresInSeconds) {
        this.imageId = imageId;
        this.s3Key = s3Key;
        this.uploadUrl = uploadUrl;
        this.expiresInSeconds = expiresInSeconds;
    }

}
