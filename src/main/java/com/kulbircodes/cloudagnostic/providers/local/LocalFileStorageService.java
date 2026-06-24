package com.kulbircodes.cloudagnostic.providers.local;

import com.kulbircodes.cloudagnostic.core.StorageService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.*;
import java.util.List;
import java.util.stream.Stream;

public class LocalFileStorageService implements StorageService {

    private static final Logger log = LoggerFactory.getLogger(LocalFileStorageService.class);
    private final Path rootPath;

    public LocalFileStorageService(String rootDirectory) {
        this.rootPath = Paths.get(rootDirectory);
        log.info("Initialized local file storage provider at: {}", rootDirectory);
    }

    @Override
    public void upload(String container, String key, byte[] data, String contentType) {
        try {
            Path filePath = resolvePath(container, key);
            Files.createDirectories(filePath.getParent());
            Files.write(filePath, data);
            log.debug("Stored {} in local://{}", key, container);
        } catch (IOException e) {
            throw new RuntimeException("Failed to store file: " + key, e);
        }
    }

    @Override
    public void upload(String container, String key, InputStream inputStream, String contentType) {
        try {
            Path filePath = resolvePath(container, key);
            Files.createDirectories(filePath.getParent());
            Files.copy(inputStream, filePath, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new RuntimeException("Failed to store file: " + key, e);
        }
    }

    @Override
    public byte[] download(String container, String key) {
        try {
            return Files.readAllBytes(resolvePath(container, key));
        } catch (IOException e) {
            throw new RuntimeException("Failed to read file: " + key, e);
        }
    }

    @Override
    public void delete(String container, String key) {
        try {
            Files.deleteIfExists(resolvePath(container, key));
        } catch (IOException e) {
            throw new RuntimeException("Failed to delete file: " + key, e);
        }
    }

    @Override
    public boolean exists(String container, String key) {
        return Files.exists(resolvePath(container, key));
    }

    @Override
    public List<String> list(String container, String prefix) {
        Path containerPath = rootPath.resolve(container);
        try (Stream<Path> stream = Files.walk(containerPath)) {
            return stream
                .filter(Files::isRegularFile)
                .map(containerPath::relativize)
                .map(Path::toString)
                .filter(name -> prefix == null || name.startsWith(prefix))
                .toList();
        } catch (IOException e) {
            throw new RuntimeException("Failed to list files in: " + container, e);
        }
    }

    @Override
    public String generatePresignedUrl(String container, String key, int expirationMinutes) {
        return "file://" + resolvePath(container, key).toAbsolutePath();
    }

    private Path resolvePath(String container, String key) {
        return rootPath.resolve(container).resolve(key);
    }
}
