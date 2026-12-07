package com.malisamaj.tournament.service.image;

public interface ImageStorageService {

    StoredImage store(byte[] data, String extension);

    default StoredImage storeInFolder(byte[] data, String extension, String folder) {
        return store(data, extension);
    }

    default StoredImage storePrivate(byte[] data, String extension) {
        throw new UnsupportedOperationException(
                "Private image storage is not configured"
        );
    }

    void delete(String publicId);
}