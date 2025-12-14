package org.example.tuki.controller;

import java.util.List;
import java.util.stream.Collectors;

import org.example.tuki.dto.IndexImageRequest;
import org.example.tuki.dto.PresignedUploadResponse;
import org.example.tuki.dto.SearchImageResponse;
import org.example.tuki.model.ImageRecord;
import org.example.tuki.service.ImageIndexService;
import org.example.tuki.service.ImageUploadService;
import org.springframework.http.HttpStatus;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/images")
public class ImageController {

    private final ImageUploadService uploadService;
    private final ImageIndexService indexService;

    public ImageController(ImageUploadService uploadService, ImageIndexService indexService) {
        this.uploadService = uploadService;
        this.indexService = indexService;
    }

    @PostMapping("/presign")
    public PresignedUploadResponse createUploadUrl(@RequestParam(name = "contentType", required = false) String contentType) {
        return uploadService.createUploadUrl(contentType);
    }

    @PostMapping("/index")
    @ResponseStatus(HttpStatus.CREATED)
    public ImageRecord indexImage(@Valid @RequestBody IndexImageRequest request) {
        return indexService.indexImage(request.getImageId(), request.getS3Key());
    }

    @GetMapping("/search")
    public List<SearchImageResponse> search(@RequestParam("q") String query) {
        if (!StringUtils.hasText(query)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Query parameter 'q' is required");
        }
        List<ImageRecord> records = indexService.searchByLabel(query);
        return records.stream()
                .map(record -> new SearchImageResponse(
                        record.getImageId(),
                        record.getS3Key(),
                        record.getLabels(),
                        record.getCreatedAt(),
                        uploadService.createViewUrl(record.getS3Key())
                ))
                .collect(Collectors.toList());
    }
}
