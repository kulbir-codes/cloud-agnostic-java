package com.kulbircodes.cloudagnostic.providers.aws;

import com.kulbircodes.cloudagnostic.core.StorageService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.*;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.GetObjectPresignRequest;

import java.io.InputStream;
import java.time.Duration;
import java.util.List;

public class S3StorageService implements StorageService {

    private static final Logger log = LoggerFactory.getLogger(S3StorageService.class);
    private final S3Client s3Client;
    private final S3Presigner s3Presigner;

    public S3StorageService(S3Client s3Client, S3Presigner s3Presigner) {
        this.s3Client = s3Client;
        this.s3Presigner = s3Presigner;
        log.info("Initialized AWS S3 storage provider");
    }

    @Override
    public void upload(String container, String key, byte[] data, String contentType) {
        s3Client.putObject(
            PutObjectRequest.builder()
                .bucket(container)
                .key(key)
                .contentType(contentType)
                .build(),
            RequestBody.fromBytes(data)
        );
        log.debug("Uploaded {} to s3://{}", key, container);
    }

    @Override
    public void upload(String container, String key, InputStream inputStream, String contentType) {
        s3Client.putObject(
            PutObjectRequest.builder()
                .bucket(container)
                .key(key)
                .contentType(contentType)
                .build(),
            RequestBody.fromInputStream(inputStream, -1)
        );
    }

    @Override
    public byte[] download(String container, String key) {
        return s3Client.getObjectAsBytes(
            GetObjectRequest.builder()
                .bucket(container)
                .key(key)
                .build()
        ).asByteArray();
    }

    @Override
    public void delete(String container, String key) {
        s3Client.deleteObject(
            DeleteObjectRequest.builder()
                .bucket(container)
                .key(key)
                .build()
        );
    }

    @Override
    public boolean exists(String container, String key) {
        try {
            s3Client.headObject(HeadObjectRequest.builder()
                .bucket(container)
                .key(key)
                .build());
            return true;
        } catch (NoSuchKeyException e) {
            return false;
        }
    }

    @Override
    public List<String> list(String container, String prefix) {
        ListObjectsV2Response response = s3Client.listObjectsV2(
            ListObjectsV2Request.builder()
                .bucket(container)
                .prefix(prefix)
                .build()
        );
        return response.contents().stream()
            .map(S3Object::key)
            .toList();
    }

    @Override
    public String generatePresignedUrl(String container, String key, int expirationMinutes) {
        return s3Presigner.presignGetObject(
            GetObjectPresignRequest.builder()
                .signatureDuration(Duration.ofMinutes(expirationMinutes))
                .getObjectRequest(r -> r.bucket(container).key(key))
                .build()
        ).url().toString();
    }
}
