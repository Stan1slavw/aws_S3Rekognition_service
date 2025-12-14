package org.example.tuki.model;

import java.time.Instant;
import java.util.LinkedHashSet;
import java.util.Set;

import lombok.Getter;
import lombok.Setter;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbBean;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbPartitionKey;

@Getter
@Setter
@DynamoDbBean
public class ImageRecord {

    @Getter(onMethod_ = @DynamoDbPartitionKey)
    private String imageId;

    private String s3Key;
    private Set<String> labels = new LinkedHashSet<>();
    private Instant createdAt;
}
