package com.malisamaj.tournament.service.image;

import com.malisamaj.tournament.exception.ApiException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

/**
 * DEVELOPMENT FALLBACK: saves photographs in a local folder and serves them from /uploads/**.
 * Used automatically when Cloudinary credentials are not configured.
 * Do not use this on Render's free plan: its disk is wiped on every deploy/restart.
 */
@Slf4j
public class LocalImageStorageService implements ImageStorageService {

    private static final String PREFIX = "local/";

    private final Path root;
    private final String publicBaseUrl;

    public LocalImageStorageService(String uploadDir, String publicBaseUrl) {
        this.root = Paths.get(uploadDir).toAbsolutePath().normalize();
        this.publicBaseUrl = publicBaseUrl.replaceAll("/+$", "");
        try {
            Files.createDirectories(root);
        } catch (IOException e) {
            throw new IllegalStateException("Cannot create upload folder " + root, e);
        }
    }

    @Override
    public StoredImage store(byte[] data, String extension) {
        // The file name is generated here (never taken from the user), so path tricks are impossible.
        String filename = UUID.randomUUID() + "." + extension;
        try {
            Files.write(root.resolve(filename), data);
        } catch (IOException e) {
            log.error("Could not write local image", e);
            throw new ApiException(HttpStatus.INTERNAL_SERVER_ERROR, "Could not save the photograph. Please try again.");
        }
        return new StoredImage(publicBaseUrl + "/uploads/" + filename, PREFIX + filename);
    }

    @Override
    public void delete(String publicId) {
        if (publicId == null || !publicId.startsWith(PREFIX)) {
            return;
        }
        String filename = publicId.substring(PREFIX.length());
        if (filename.contains("/") || filename.contains("\\") || filename.contains("..")) {
            return;
        }
        try {
            Files.deleteIfExists(root.resolve(filename));
        } catch (IOException e) {
            log.warn("Could not delete local image {}: {}", filename, e.getMessage());
        }
    }
}
