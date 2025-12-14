package org.example.tuki.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class IndexImageRequest {

    @NotBlank
    private String imageId;
    @NotBlank
    private String s3Key;

}
