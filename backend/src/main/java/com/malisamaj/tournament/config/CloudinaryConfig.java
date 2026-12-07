package com.malisamaj.tournament.config;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import com.malisamaj.tournament.service.image.CloudinaryImageStorageService;
import com.malisamaj.tournament.service.image.ImageStorageService;
import com.malisamaj.tournament.service.image.LocalImageStorageService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Chooses where photographs are stored.
 * <ul>
 *   <li>All three CLOUDINARY_* variables set  -> Cloudinary</li>
 *   <li>Otherwise                              -> local folder (development fallback)</li>
 * </ul>
 * To switch to Cloudinary later, just set the variables and restart. No code change is needed.
 */
@Configuration
@Slf4j
public class CloudinaryConfig {

    @Bean
    public ImageStorageService imageStorageService(
            @Value("${cloudinary.cloud-name:}") String cloudName,
            @Value("${cloudinary.api-key:}") String apiKey,
            @Value("${cloudinary.api-secret:}") String apiSecret,
            @Value("${app.upload-dir:uploads}") String uploadDir,
            @Value("${app.public-base-url:http://localhost:8080}") String publicBaseUrl) {

        boolean configured = !cloudName.isBlank() && !apiKey.isBlank() && !apiSecret.isBlank();
        if (configured) {
            log.info("Image storage: Cloudinary (cloud '{}')", cloudName);
            Cloudinary cloudinary = new Cloudinary(ObjectUtils.asMap(
                    "cloud_name", cloudName.trim(),
                    "api_key", apiKey.trim(),
                    "api_secret", apiSecret.trim(),
                    "secure", true));
            return new CloudinaryImageStorageService(cloudinary);
        }
        log.warn("Image storage: LOCAL FOLDER '{}'. Cloudinary credentials are not set "
                + "(CLOUDINARY_CLOUD_NAME / CLOUDINARY_API_KEY / CLOUDINARY_API_SECRET). "
                + "This is fine for development only.", uploadDir);
        return new LocalImageStorageService(uploadDir, publicBaseUrl);
    }
}
