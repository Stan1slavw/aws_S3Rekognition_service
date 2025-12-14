package org.example.tuki.config;

import java.time.Duration;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Setter
@Getter
@ConfigurationProperties(prefix = "aws")
public class AwsProperties {

    private String region;
    private String bucket;
    private String table;
    private Duration uploadUrlTtl = Duration.ofMinutes(15);
    private int minConfidence = 75;
    private String accessKey;
    private String secretKey;

}
