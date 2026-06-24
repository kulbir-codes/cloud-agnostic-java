package com.kulbircodes.cloudagnostic.core;

import java.io.InputStream;
import java.util.List;

/**
 * Provider-agnostic storage abstraction. Implementations: AWS S3, Azure Blob, Local filesystem.
 */
public interface StorageService {

    void upload(String container, String key, byte[] data, String contentType);

    void upload(String container, String key, InputStream inputStream, String contentType);

    byte[] download(String container, String key);

    void delete(String container, String key);

    boolean exists(String container, String key);

    List<String> list(String container, String prefix);

    String generatePresignedUrl(String container, String key, int expirationMinutes);
}
