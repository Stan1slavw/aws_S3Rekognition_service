package org.example.tuki.dto;

import java.time.Instant;
import java.util.Set;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SearchImageResponse {

    private String imageId;
    private String s3Key;
    private Set<String> labels;
    private Instant createdAt;
    private String viewUrl;
}
