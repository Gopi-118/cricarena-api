package com.cricarena.service.storage;

import com.github.benmanes.caffeine.cache.Cache;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.GetObjectPresignRequest;

import java.io.IOException;
import java.time.Duration;
import java.util.Set;


@Service
public class S3StorageService {

    private final S3Client s3Client;
    private final S3Presigner s3Presigner;

    private static final long MAX_FILE_SIZE = 5 * 1024 * 1024;

    private static final Set<String> ALLOWED_TYPES = Set.of(
            "image/jpeg",
            "image/png",
            "image/webp"
    );

    private static final Set<String> ALLOWED_FOLDERS = Set.of(
            "players",
            "teams",
            "tournaments",
            "matches"
    );

    @Value("${aws.s3.bucket-name}")
    private String cricarenaBucketName;

    private final Cache<String, String> imageUrlCache;

    public S3StorageService(S3Client s3Client, S3Presigner s3Presigner, Cache<String, String> imageUrlCache) {
        this.s3Client = s3Client;
        this.s3Presigner = s3Presigner;
        this.imageUrlCache = imageUrlCache;
    }

    public String uploadImage(MultipartFile file,String folderName,String Id){
        validateImage(file);
        validateFolder(folderName);

        if (Id == null || Id.isBlank()
                || Id.contains("/") || Id.contains("\\")) {
            throw new IllegalArgumentException("Invalid entity ID");
        }
        String contentType = file.getContentType();

        String extension = switch (contentType) {
            case "image/jpeg" -> ".jpg";
            case "image/png" -> ".png";
            case "image/webp" -> ".webp";
            default -> throw new IllegalArgumentException(
                    "Unsupported image format"
            );
        };

        String imageKey = folderName + "/" + Id + "/"+ extension;

        try {
            PutObjectRequest putRequest = PutObjectRequest.builder()
                                           .bucket(cricarenaBucketName)
                                           .key(imageKey)
                                           .contentType(contentType)
                                           .build();

            s3Client.putObject(putRequest,RequestBody.fromInputStream(file.getInputStream(),file.getSize()));

            return imageKey;

        } catch (IOException exception) {
            throw new RuntimeException(
                    "Failed to upload image to S3",
                    exception
            );
        }
    }

    private void validateImage(MultipartFile file) {

        if(file == null || file.isEmpty()){
            throw new IllegalArgumentException("Image file is required");
        }

        if(file.getSize() > MAX_FILE_SIZE){
            throw new IllegalArgumentException("Image size must not exceed 5 MB");
        }

        if(!ALLOWED_TYPES.contains(file.getContentType())){
            throw new IllegalArgumentException("Invalid image type. Only JPEG, PNG, and WEBP are allowed");
        }

    }

    private void validateFolder(String folderName) {
        if(!ALLOWED_FOLDERS.contains(folderName)){
            throw new IllegalArgumentException("Invalid folder. Only the following folders are allowed: " + ALLOWED_FOLDERS);
        }
    }

    public String generateImageUrl(String imageKey) {
        return imageUrlCache.get(imageKey, key -> {

            GetObjectRequest getRequest =
                    GetObjectRequest.builder()
                            .bucket(cricarenaBucketName)
                            .key(key)
                            .build();

            GetObjectPresignRequest presignRequest =
                    GetObjectPresignRequest.builder()
                            .signatureDuration(Duration.ofHours(12))
                            .getObjectRequest(getRequest)
                            .build();

            return s3Presigner.presignGetObject(presignRequest)
                    .url()
                    .toString();
        });
    }

    public void deleteImage(String imageKey) {

        if (imageKey == null || imageKey.isBlank()) {
            return;
        }

        s3Client.deleteObject(
                DeleteObjectRequest.builder()
                        .bucket(cricarenaBucketName)
                        .key(imageKey)
                        .build()
        );
        imageUrlCache.invalidate(imageKey);
    }

}
