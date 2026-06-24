package com.kulbircodes.cloudagnostic.providers.azure;

import com.azure.storage.blob.BlobClient;
import com.azure.storage.blob.BlobContainerClient;
import com.azure.storage.blob.BlobServiceClient;
import com.azure.storage.blob.models.BlobItem;
import com.azure.storage.blob.sas.BlobSasPermission;
import com.azure.storage.blob.sas.BlobServiceSasSignatureValues;
import com.kulbircodes.cloudagnostic.core.StorageService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.time.OffsetDateTime;
import java.util.List;

public class BlobStorageService implements StorageService {

    private static final Logger log = LoggerFactory.getLogger(BlobStorageService.class);
    private final BlobServiceClient blobServiceClient;

    public BlobStorageService(BlobServiceClient blobServiceClient) {
        this.blobServiceClient = blobServiceClient;
        log.info("Initialized Azure Blob storage provider");
    }

    @Override
    public void upload(String container, String key, byte[] data, String contentType) {
        BlobClient blobClient = getBlobClient(container, key);
        blobClient.upload(new ByteArrayInputStream(data), data.length, true);
        log.debug("Uploaded {} to azure://{}", key, container);
    }

    @Override
    public void upload(String container, String key, InputStream inputStream, String contentType) {
        BlobClient blobClient = getBlobClient(container, key);
        blobClient.upload(inputStream, true);
    }

    @Override
    public byte[] download(String container, String key) {
        BlobClient blobClient = getBlobClient(container, key);
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        blobClient.downloadStream(outputStream);
        return outputStream.toByteArray();
    }

    @Override
    public void delete(String container, String key) {
        getBlobClient(container, key).deleteIfExists();
    }

    @Override
    public boolean exists(String container, String key) {
        return getBlobClient(container, key).exists();
    }

    @Override
    public List<String> list(String container, String prefix) {
        BlobContainerClient containerClient = blobServiceClient.getBlobContainerClient(container);
        return containerClient.listBlobsByHierarchy(prefix).stream()
            .map(BlobItem::getName)
            .toList();
    }

    @Override
    public String generatePresignedUrl(String container, String key, int expirationMinutes) {
        BlobClient blobClient = getBlobClient(container, key);
        BlobServiceSasSignatureValues sasValues = new BlobServiceSasSignatureValues(
            OffsetDateTime.now().plusMinutes(expirationMinutes),
            new BlobSasPermission().setReadPermission(true)
        );
        return blobClient.getBlobUrl() + "?" + blobClient.generateSas(sasValues);
    }

    private BlobClient getBlobClient(String container, String key) {
        return blobServiceClient.getBlobContainerClient(container).getBlobClient(key);
    }
}
