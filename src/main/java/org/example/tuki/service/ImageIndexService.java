package org.example.tuki.service;

import java.time.Instant;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

import org.example.tuki.config.AwsProperties;
import org.example.tuki.model.ImageRecord;
import org.springframework.stereotype.Service;
import org.springframework.util.Assert;
import org.springframework.util.StringUtils;

import software.amazon.awssdk.enhanced.dynamodb.DynamoDbEnhancedClient;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbTable;
import software.amazon.awssdk.enhanced.dynamodb.TableSchema;
import software.amazon.awssdk.services.rekognition.RekognitionClient;
import software.amazon.awssdk.services.rekognition.model.DetectLabelsRequest;
import software.amazon.awssdk.services.rekognition.model.Image;
import software.amazon.awssdk.services.rekognition.model.Label;
import software.amazon.awssdk.services.rekognition.model.S3Object;

@Service
public class ImageIndexService {

    private final AwsProperties properties;
    private final RekognitionClient rekognition;
    private final DynamoDbEnhancedClient dynamoDbEnhancedClient;

    public ImageIndexService(AwsProperties properties,
                             RekognitionClient rekognitionClient,
                             DynamoDbEnhancedClient dynamoDbEnhancedClient) {
        this.properties = properties;
        this.rekognition = rekognitionClient;
        this.dynamoDbEnhancedClient = dynamoDbEnhancedClient;
    }

    public ImageRecord indexImage(String imageId, String s3Key) {
        Assert.hasText(properties.getBucket(), "AWS bucket must be configured");
        Assert.hasText(properties.getTable(), "DynamoDB table must be configured");

        DetectLabelsRequest request = DetectLabelsRequest.builder()
                .image(Image.builder()
                        .s3Object(S3Object.builder()
                                .bucket(properties.getBucket())
                                .name(s3Key)
                                .build())
                        .build())
                .maxLabels(20)
                .minConfidence((float) properties.getMinConfidence())
                .build();

        List<Label> labels = rekognition.detectLabels(request).labels();
        Set<String> normalized = labels.stream()
                .filter(label -> label.confidence() >= properties.getMinConfidence())
                .map(Label::name)
                .filter(StringUtils::hasText)
                .map(name -> name.toLowerCase(Locale.US))
                .collect(Collectors.toCollection(LinkedHashSet::new));

        ImageRecord record = new ImageRecord();
        record.setImageId(imageId);
        record.setS3Key(s3Key);
        record.setLabels(normalized);
        record.setCreatedAt(Instant.now());

        table().putItem(record);
        return record;
    }

    public List<ImageRecord> searchByLabel(String query) {
        String normalizedQuery = query.toLowerCase(Locale.US);
        return table().scan()
                .items()
                .stream()
                .filter(item -> item.getLabels() != null
                        && item.getLabels().stream().anyMatch(label -> label.contains(normalizedQuery)))
                .collect(Collectors.toList());
    }

    private DynamoDbTable<ImageRecord> table() {
        Assert.hasText(properties.getTable(), "DynamoDB table must be configured");
        return dynamoDbEnhancedClient.table(properties.getTable(), TableSchema.fromBean(ImageRecord.class));
    }
}
