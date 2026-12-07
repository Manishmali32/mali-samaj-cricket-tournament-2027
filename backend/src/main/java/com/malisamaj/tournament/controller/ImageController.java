package com.malisamaj.tournament.controller;

import com.malisamaj.tournament.dto.PlayerDtos.ImageUploadResponse;
import com.malisamaj.tournament.service.image.ImageService;
import com.malisamaj.tournament.service.image.StoredImage;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/images")
@RequiredArgsConstructor
public class ImageController {

    private final ImageService imageService;

    /** Logged-in users only (see SecurityConfig). Validates (JPG/PNG, max 2 MB) and stores the image. */
    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ImageUploadResponse upload(@RequestPart("file") MultipartFile file) {
        StoredImage image = imageService.upload(file);
        return new ImageUploadResponse(image.url(), image.publicId());
    }
}
