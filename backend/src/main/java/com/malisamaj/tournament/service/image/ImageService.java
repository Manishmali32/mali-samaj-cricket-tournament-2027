
package com.malisamaj.tournament.service.image;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
@RequiredArgsConstructor
public class ImageService {

    private final ImageValidator validator;
    private final ImageStorageService storage;

    public StoredImage upload(MultipartFile file) {
        ImageValidator.ValidatedImage image = validator.validate(file);
        return storage.store(image.data(), image.extension());
    }

    public StoredImage uploadToFolder(MultipartFile file, String folder) {
        ImageValidator.ValidatedImage image = validator.validate(file);
        return storage.storeInFolder(image.data(), image.extension(), folder);
    }

    public void delete(String publicId) {
        storage.delete(publicId);
    }
}
