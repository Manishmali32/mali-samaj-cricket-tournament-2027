
package com.malisamaj.tournament.service.image;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import com.malisamaj.tournament.exception.ApiException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;

import java.io.IOException;
import java.util.Map;

@Slf4j
public class CloudinaryImageStorageService implements ImageStorageService {

    private static final String PLAYER_FOLDER = "mali-samaj-2027/players";

    private final Cloudinary cloudinary;

    public CloudinaryImageStorageService(Cloudinary cloudinary) {
        this.cloudinary = cloudinary;
    }

    @Override
    public StoredImage store(byte[] data, String extension) {
        return storeInFolder(data, extension, PLAYER_FOLDER);
    }

    @Override
    public StoredImage storeInFolder(byte[] data, String extension, String folder) {
        try {
            Map result = cloudinary.uploader().upload(data, ObjectUtils.asMap(
                    "folder", folder,
                    "resource_type", "image",
                    "unique_filename", true,
                    "overwrite", false
            ));

            Object url = result.get("secure_url");
            Object publicId = result.get("public_id");

            if (url == null || publicId == null) {
                throw new IOException("Cloudinary response missing image details");
            }

            return new StoredImage(url.toString(), publicId.toString());

        } catch (IOException | RuntimeException e) {
            log.error("Cloudinary upload failed", e);
            throw new ApiException(
                    HttpStatus.BAD_GATEWAY,
                    "Image upload failed. Please try again."
            );
        }
    }

    @Override
    public void delete(String publicId) {
        if (publicId == null || publicId.isBlank()) {
            return;
        }

        try {
            cloudinary.uploader().destroy(publicId, ObjectUtils.emptyMap());
        } catch (IOException | RuntimeException e) {
            log.warn("Could not delete Cloudinary image {}: {}", publicId, e.getMessage());
        }
    }
}
